package com.iot.common.constant;

public class IotConstant {
    
    public static final class Device {
        public static final String TOPIC_TELEMETRY = "iot/{deviceId}/telemetry";
        public static final String TOPIC_HEARTBEAT = "iot/{deviceId}/heartbeat";
        public static final String TOPIC_COMMAND = "iot/{deviceId}/command";
        public static final String TOPIC_RESPONSE = "iot/{deviceId}/response";
        
        public static final int DEFAULT_HEARTBEAT_TIMEOUT = 60;
        public static final int DEFAULT_CHECK_INTERVAL = 30;
        public static final String STATUS_ONLINE = "Online";
        public static final String STATUS_OFFLINE = "Offline";
        public static final String STATUS_ALERT = "Alert";
        public static final String STATUS_DISABLED = "Disabled";
    }
    
    public static final class Redis {
        public static final String DEVICE_ONLINE_KEY_PREFIX = "device:online:";
        public static final String DEVICE_STATUS_EVENTS_KEY_PREFIX = "device:status:events:";
        public static final String DEVICE_STATUS_CHECK_LOCK_KEY = "device:status:check:lock";
        public static final int STATUS_EVENTS_MAX_SIZE = 100;
        public static final long LOCK_EXPIRE_SECONDS = 60;
    }
    
    public static final class Kafka {
        public static final String TOPIC_RAW = "iot.raw";
        public static final String TOPIC_PROCESSED = "iot.processed";
        public static final String TOPIC_ALERT = "iot.alert";
        public static final String TOPIC_TELEMETRY = "iot.device.telemetry";
        public static final String TOPIC_HEARTBEAT = "iot.device.heartbeat";
        public static final String TOPIC_DEVICE_ALERT = "iot.device.alert";
        public static final String TOPIC_DEVICE_STATUS = "iot.device.status";
    }
    
    public static final class InfluxDB {
        public static final String BUCKET_TELEMETRY = "telemetry";
        public static final String MEASUREMENT_SENSOR = "sensor";
        public static final String MEASUREMENT_GPS = "gps";
        public static final String MEASUREMENT_ENERGY = "energy";
    }
    
    public static final class Alert {
        public static final String SEVERITY_INFO = "Info";
        public static final String SEVERITY_WARNING = "Warning";
        public static final String SEVERITY_CRITICAL = "Critical";
        
        public static final String STATUS_TRIGGERED = "Triggered";
        public static final String STATUS_ACKNOWLEDGED = "Acknowledged";
        public static final String STATUS_RECOVERED = "Recovered";
        public static final String STATUS_CLOSED = "Closed";
    }
    
    public static final class Point {
        public static final String DATA_TYPE_INTEGER = "integer";
        public static final String DATA_TYPE_FLOAT = "float";
        public static final String DATA_TYPE_BOOLEAN = "boolean";
        public static final String DATA_TYPE_STRING = "string";
        
        public static final String ACCESS_READ = "read";
        public static final String ACCESS_WRITE = "write";
        public static final String ACCESS_READ_WRITE = "read_write";
        
        public static final String QUALITY_GOOD = "good";
        public static final String QUALITY_BAD = "bad";
        public static final String QUALITY_UNCERTAIN = "uncertain";
    }
}
