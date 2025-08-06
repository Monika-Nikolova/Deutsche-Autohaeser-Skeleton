package softuni.exam.service.impl;

import jakarta.xml.bind.JAXBException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.DealerInputDto;
import softuni.exam.models.dto.DealersImportDto;
import softuni.exam.models.entity.Car;
import softuni.exam.models.entity.Dealer;
import softuni.exam.repository.DealerRepository;
import softuni.exam.service.DealerService;
import softuni.exam.util.ValidationUtilImpl;
import softuni.exam.util.XmlParserImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Service
public class DealerServiceImpl implements DealerService {


    private final DealerRepository dealerRepository;
    private final ValidationUtilImpl validationUtilImpl;
    private final ModelMapper modelMapper;
    private final CarServiceImpl carServiceImpl;
    private final XmlParserImpl xmlParserImpl;

    public DealerServiceImpl(DealerRepository dealerRepository, ValidationUtilImpl validationUtilImpl, ModelMapper modelMapper, CarServiceImpl carServiceImpl, XmlParserImpl xmlParserImpl) {
        this.dealerRepository = dealerRepository;
        this.validationUtilImpl = validationUtilImpl;
        this.modelMapper = modelMapper;
        this.carServiceImpl = carServiceImpl;
        this.xmlParserImpl = xmlParserImpl;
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
        DealersImportDto dealersDto = xmlParserImpl.fromXml(readDealersFromFile(), DealersImportDto.class);
        StringBuilder message = new StringBuilder();

        dealersDto.getDealerDtos()
                .stream()
                .filter(dealerDto -> {
                    boolean isValid = validationUtilImpl.isValid(dealerDto);
                    Optional<Dealer> dealer = dealerRepository.findByFirstNameAndLastName(dealerDto.getFirstName(), dealerDto.getLastName());
                    Optional<Car> carById = carServiceImpl.findCarById(dealerDto.getOfferingCar());
                    if (dealer.isPresent() || carById.isEmpty()) {
                        isValid = false;
                    }

                    message.append(isValid ? String.format("Successfully imported dealer %s %s",
                                    dealerDto.getFirstName(),dealerDto.getLastName())
                                    : "Invalid dealer")
                            .append(System.lineSeparator());
                    return isValid;
                })
                .map(dealerDto -> {
                    Dealer dealer = modelMapper.map(dealerDto, Dealer.class);
                    dealer.setOfferingCar(carServiceImpl.findCarById(dealerDto.getOfferingCar()).get());
                    return dealer;
                })
                .forEach(dealerRepository::saveAndFlush);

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
