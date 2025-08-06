package softuni.exam.models.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "dealers")
public class Dealer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "average_monthly_turnover", nullable = false)
    private double AvgMonthlyTurnover;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "first_name", nullable = false, unique = true)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "salary", nullable = false)
    private double salary;

    @ManyToOne
    @JoinColumn(name = "offering_car_id")
    private Car offeringCar;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getAvgMonthlyTurnover() {
        return AvgMonthlyTurnover;
    }

    public void setAvgMonthlyTurnover(double avgMonthlyTurnover) {
        AvgMonthlyTurnover = avgMonthlyTurnover;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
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

    public Car getOfferingCar() {
        return offeringCar;
    }

    public void setOfferingCar(Car offeringCar) {
        this.offeringCar = offeringCar;
    }
}
