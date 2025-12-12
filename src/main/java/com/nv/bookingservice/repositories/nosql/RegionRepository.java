package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Region;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegionRepository extends MongoRepository<Region, String> {
}
