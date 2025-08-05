package softuni.exam.service.impl;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.DealerInputDto;
import softuni.exam.models.dto.DealersImportDto;
import softuni.exam.models.entity.Car;
import softuni.exam.models.entity.Dealer;
import softuni.exam.models.entity.Dealership;
import softuni.exam.repository.DealerRepository;
import softuni.exam.service.DealerService;
import softuni.exam.util.ValidationUtilImpl;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class DealerServiceImpl implements DealerService {


    private final DealerRepository dealerRepository;
    private final ValidationUtilImpl validationUtilImpl;
    private final ModelMapper modelMapper;
    private final JAXBContext jaxbContext;
    private final CarServiceImpl carServiceImpl;

    public DealerServiceImpl(DealerRepository dealerRepository, ValidationUtilImpl validationUtilImpl, ModelMapper modelMapper, JAXBContext jaxbContext, CarServiceImpl carServiceImpl) {
        this.dealerRepository = dealerRepository;
        this.validationUtilImpl = validationUtilImpl;
        this.modelMapper = modelMapper;
        this.jaxbContext = jaxbContext;
        this.carServiceImpl = carServiceImpl;
    }

    @Override
    public boolean areImported() {
        return dealerRepository.count() > 0;
    }

    @Override
    public String readDealersFromFile() throws IOException {
        Path path = Path.of("src/main/resources/files/xml/dealers.xml");
        return Files.readString(path);
    }

    @Override
    public String importDealers() throws IOException, JAXBException {
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        DealersImportDto dealersDto;

        String imporXml = readDealersFromFile();
        try (StringReader stringReader = new StringReader(imporXml)) {
            dealersDto = (DealersImportDto) unmarshaller.unmarshal(stringReader);
        }

        StringBuilder message = new StringBuilder();
        for (DealerInputDto dealerDto : dealersDto.getDealers()) {
            Dealer dealer = create(dealerDto);
            if (dealer == null) {
                message.append(String.format("Invalid dealer%n"));
            }else {
                message.append(String.format("Successfully imported dealer %s %s%n", dealer.getFirstName(), dealer.getLastName()));
            }
        }

        return message.toString().trim();
    }

    private Dealer create(DealerInputDto dealerImportDto ) {
        if (!validationUtilImpl.isValid(dealerImportDto)) {
            return null;
        }

        try {
            Dealer dealer = modelMapper.map(dealerImportDto, Dealer.class);

            Long offeringCarId = dealerImportDto.getOfferingCar();

            if (offeringCarId != null) {
                Car car = carServiceImpl.getReferenceById(offeringCarId);
                dealer.setOfferingCar(car);
            }

            dealerRepository.save(dealer);

            return dealer;
        } catch (Exception e) {
            return null;
        }
    }
}
