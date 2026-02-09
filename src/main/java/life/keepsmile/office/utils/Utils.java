package life.keepsmile.office.utils;

import java.time.Instant;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Utils {

    /**
     * 현재시간을 unix time 으로
     * @return
     */
    public static long getNowUnixTime() {
    	Instant now = Instant.now();
        long unixTime = now.getEpochSecond();
        return unixTime;
    }

	
}