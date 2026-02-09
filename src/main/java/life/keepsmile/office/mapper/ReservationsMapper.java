package life.keepsmile.office.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import life.keepsmile.office.bean.ReservationHistoryRow;
import life.keepsmile.office.bean.Reservations;
import life.keepsmile.office.mapper.generic.GenericMapper;

@Mapper
public interface ReservationsMapper extends GenericMapper<Reservations> {
	
    List<ReservationHistoryRow> getHistoryByPatient(
            @Param("patient_name") String patientName,
            @Param("patient_phone_number") String patientPhoneNumber,
            @Param("limit") int limit
    );
}
