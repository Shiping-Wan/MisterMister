package org.example.app.database;

import org.example.app.dto.DataDto;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

//retrieves data from database
public interface DataRepository extends Repository<DataDto> {

    List<DataDto> findBetweenDates(LocalDateTime startDate, LocalDateTime endDate) throws IOException;
}
