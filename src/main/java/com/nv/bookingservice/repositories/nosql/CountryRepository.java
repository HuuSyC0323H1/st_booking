package com.nv.bookingservice.repositories.nosql;
import com.nv.bookingservice.model.document.Country;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface CountryRepository extends MongoRepository<Country, String> {
}