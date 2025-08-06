package softuni.exam.models.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@XmlRootElement(name = "dealers")
@XmlAccessorType(XmlAccessType.FIELD)
public class DealersImportDto {

    @XmlElement(name = "dealer")
    private List<DealerInputDto> dealers;

    public List<DealerInputDto> getDealerDtos() {
        return dealers;
    }

    public void setDealers(List<DealerInputDto> dealers) {
        this.dealers = dealers;
    }
}
