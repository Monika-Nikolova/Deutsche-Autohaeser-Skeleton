package softuni.exam.models.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import org.hibernate.validator.constraints.Length;

@XmlAccessorType(XmlAccessType.FIELD)
public class DealerInputDto {

    @XmlElement(name = "average_monthly_turnover")
    @Positive
    private double AvgMonthlyTurnover;

    @XmlElement(name = "birthday")
    private String birthday;

    @XmlElement(name = "first_name")
    @NotNull
    @Length(min = 2, max = 30)
    private String firstName;

    @XmlElement(name = "last_name")
    @NotNull
    @Length(min = 2, max = 30)
    private String lastName;

    @XmlElement(name = "salary")
    @Positive
    private double salary;

    @XmlElement(name = "offering_car_id")
    private Long offeringCar;

    public double getAvgMonthlyTurnover() {
        return AvgMonthlyTurnover;
    }

    public void setAvgMonthlyTurnover(double avgMonthlyTurnover) {
        AvgMonthlyTurnover = avgMonthlyTurnover;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public Long getOfferingCar() {
        return offeringCar;
    }

    public void setOfferingCar(Long offeringCar) {
        this.offeringCar = offeringCar;
    }
}
