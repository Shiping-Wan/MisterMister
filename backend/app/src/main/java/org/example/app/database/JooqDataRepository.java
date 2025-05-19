package org.example.app.database;

import org.example.app.dto.DataDto;
import org.example.app.tables.Data;
import org.example.app.tables.records.DataRecord;

import java.time.LocalDateTime;
import java.util.List;

public class JooqDataRepository implements DataRepository {

    // sql query
    @Override
    public List<DataDto> findBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return DslContextFactory.dslContext.selectFrom(Data.DATA)
                .where(Data.DATA.DATE.between(startDate, endDate))
                .fetchInto(DataDto.class);
    }

    @Override
    public void save(DataDto dto) {
        DataRecord record = DslContextFactory.dslContext.newRecord(Data.DATA);
        record.setTemperature(dto.temperature());
        record.setHumidity(dto.humidity());
        record.store();
    }
}
