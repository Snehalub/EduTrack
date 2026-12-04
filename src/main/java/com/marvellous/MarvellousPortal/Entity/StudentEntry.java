package com.marvellous.MarvellousPortal.Entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "StudentDetails")
@Getter
@Setter
public class StudentEntry
{
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId id;
    private String name;
    private String email;
    private String phone;

    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId batchId;
}
