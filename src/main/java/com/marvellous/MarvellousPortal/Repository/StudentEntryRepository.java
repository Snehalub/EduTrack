package com.marvellous.MarvellousPortal.Repository;

import com.marvellous.MarvellousPortal.Entity.StudentEntry;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StudentEntryRepository extends MongoRepository<StudentEntry, ObjectId>
{

}
