
package com.ttw.urbon.constants;

public final class WorkTypeConstants {

    private WorkTypeConstants() {
    }

    public static final String DELETED_SUCCESSFULLY =
            "WorkType deleted successfully";

    public static final String WORK_TYPE_NOT_FOUND =
            "WorkType not found with id: ";

    public static final String NAME_IS_REQUIRED =
            "WorkType name is required";

    public static final String ID_REQUIRED =
            "WorkType id is required";

    public static final String WORK_TYPE_REQUIRED =
            "WorkType is required";
    
    public static final String ID_FIELD = "_id";
    public static final String NAME_FIELD = "name";
    
    public static final int MAX_WORK_TYPES = 4;
    public static final long SCHEDULER_INTERVAL = 60000L;
    
    public static final String UPDATED_ON_TIME_FIELD = "updatedOnTime";
    public static final String INSERTED_ON_TIME_FIELD = "insertedOnTime";
    
    public static final String SEARCH_API = "/search";
    public static final String SEARCH_NAME_API = "/search/names";
    
    public static final String INVALID_TIME_ZONE =
            "Please provide a valid time zone";

    public static final String TIME_ZONE_PARAM = "timeZone";

    public static final String GET_ALL_BY_TIME_ZONE_API =
            "/all-by-time-zone";
}
