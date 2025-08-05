package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.DealershipInputDto;
import softuni.exam.models.entity.Dealership;
import softuni.exam.repository.DealershipRepository;
import softuni.exam.service.DealershipService;
import softuni.exam.util.ValidationUtilImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class DealershipServiceImpl implements DealershipService {

    private final ValidationUtilImpl validationUtilImpl;
    private final DealershipRepository dealershipRepository;
    private final Gson gson;
    private final ModelMapper modelMapper;

    public DealershipServiceImpl(ValidationUtilImpl validationUtilImpl, DealershipRepository dealershipRepository, Gson gson, ModelMapper modelMapper) {
        this.validationUtilImpl = validationUtilImpl;
        this.dealershipRepository = dealershipRepository;
        this.gson = gson;
        this.modelMapper = modelMapper;
    }

    @Override
    public boolean areImported() {
        return dealershipRepository.count() > 0;
    }

    @Override
    public String readDealershipsFromFile() throws IOException {
        Path path = Path.of("src/main/resources/files/json/dealerships.json");
        return Files.readString(path);
    }

    @Override
    public String importDealerships() throws IOException {
        DealershipInputDto[] dealershipDtos = gson.fromJson(readDealershipsFromFile(), DealershipInputDto[].class);

        StringBuilder message = new StringBuilder();
        for (DealershipInputDto dealershipDto : dealershipDtos) {
            Dealership createdDealership = create(dealershipDto);

            if (createdDealership == null) {
                message.append(String.format("Invalid dealership%n"));
            } else {
                message.append(String.format("Successfully imported dealership %s%n", createdDealership.getName()));
            }
        }
        return message.toString().trim();
    }

    @Override
    public Dealership getReferenceById(Long id) {
        return dealershipRepository.getReferenceById(id);
    }

    private Dealership create(DealershipInputDto dealershipDto ) {
        if (!validationUtilImpl.isValid(dealershipDto)) {
            return null;
        }

        try {
            Dealership dealership = modelMapper.map(dealershipDto, Dealership.class);
            dealershipRepository.save(dealership);

            return dealership;
        } catch (Exception e) {
            return null;
        }
    }
}
