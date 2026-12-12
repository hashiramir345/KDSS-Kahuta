package com.kdss.portal;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
public class AttendanceRecordsTest {
 @Test public void attendanceMath(){assertEquals(94,AttendanceMath.percent(47,3));assertEquals(-1,AttendanceMath.percent(0,0));assertEquals(100,AttendanceMath.percent(1,0));assertEquals(0,AttendanceMath.percent(0,1));}
}
