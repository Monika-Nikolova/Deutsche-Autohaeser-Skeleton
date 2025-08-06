package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.CarInputDto;
import softuni.exam.models.dto.DealershipInputDto;
import softuni.exam.models.entity.Car;
import softuni.exam.models.entity.CarType;
import softuni.exam.models.entity.Dealership;
import softuni.exam.repository.CarRepository;
import softuni.exam.service.CarService;
import softuni.exam.util.ValidationUtilImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
public class CarServiceImpl implements CarService {


    private final CarRepository carRepository;
    private final ModelMapper modelMapper;
    private final ValidationUtilImpl validationUtilImpl;
    private final Gson gson;
    private final DealershipServiceImpl dealershipServiceImpl;

    public CarServiceImpl(CarRepository carRepository, ModelMapper modelMapper, ValidationUtilImpl validationUtilImpl, Gson gson, DealershipServiceImpl dealershipServiceImpl) {
        this.carRepository = carRepository;
        this.modelMapper = modelMapper;
        this.validationUtilImpl = validationUtilImpl;
        this.gson = gson;
        this.dealershipServiceImpl = dealershipServiceImpl;
    }

    @Override
    public boolean areImported() {
        return carRepository.count() > 0;
    }

    @Override
    public String readCarsFileContent() throws IOException {
        Path path = Path.of("src/main/resources/files/json/cars.json");
        return Files.readString(path);
    }

    @Override
    public String importCars() throws IOException {
        CarInputDto[] carDtos = gson.fromJson(readCarsFileContent(), CarInputDto[].class);

        StringBuilder message = new StringBuilder();
        for (CarInputDto carDto : carDtos) {
            Car car = create(carDto);
            if (car == null) {
                message.append(String.format("Invalid car%n"));
            } else {
                message.append(String.format("Successfully imported car %s - %d km.%n", car.getBrand(), car.getMileage()));
            }
        }
        return message.toString().trim();
    }

    @Override
    public String exportCars() {
        List<Car> cars = carRepository.findAllByCarTypeAndMileageLessThanOrderByMileageDesc(CarType.COMBI, 100000);

        StringBuilder message = new StringBuilder();
        for (Car car : cars) {
            message.append(String.format("Brand: %s%n", car.getBrand()));
            message.append(String.format("   *Mileage: %d km.%n", car.getMileage()));
            message.append(String.format("   **Model: %s%n", car.getModel()));
            message.append(String.format("   ***Dealership: %s%n", car.getDealership().getName()));
        }

        return message.toString();
    }

    @Override
    public Car getReferenceById(Long id) {
        return carRepository.getReferenceById(id);
    }

    private Car create(CarInputDto carInputDto ) {
        if (!validationUtilImpl.isValid(carInputDto)) {
            return null;
        }

        try {
            Car car = modelMapper.map(carInputDto, Car.class);

            Long dealershipId = carInputDto.getDealership();

            if (dealershipId != null) {
                Dealership dealership = dealershipServiceImpl.getReferenceById(dealershipId);
                car.setDealership(dealership);
            }

            carRepository.save(car);

            return car;
        } catch (Exception e) {
            return null;
        }
    }

    public Optional<Car> findCarById(Long offeringCar) {
        return carRepository.findById(offeringCar);
    }
}
