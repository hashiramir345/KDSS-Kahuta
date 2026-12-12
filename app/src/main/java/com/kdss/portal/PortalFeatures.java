package com.kdss.portal;
import java.util.*;
final class PortalFeatures {
static String[][] features(String role){switch(role){
case "Student": return new String[][]{{"profile","My Profile"},{"attendance","Attendance"},{"syllabus","My Subjects"},{"timetable","Timetable"},{"assignments","Assignments"},{"results","Exam Results"},{"materials","Study Material"},{"notices","Notifications"},{"fees","Fee Status"},{"leave","Leave Application"},{"quiz","Online Quiz"},{"library","Library"},{"insights","Performance Analysis"},{"assistant","School Assistant"},{"digitalid","Student Identity"}};
case "Teacher": return new String[][]{{"profile","My Profile"},{"classes","My Classes"},{"syllabus","My Subjects"},{"markattendance","Attendance Management"},{"manageassignments","Assignment Management"},{"marks","Marks Management"},{"exams","Exam Management"},{"timetable","Timetable"},{"uploadmaterials","Study Material"},{"performance","Student Performance"},{"leave","Leave Application"},{"notices","Notifications"},{"chat","Parent Communication"},{"insights","Performance Analysis"},{"assistant","School Assistant"}};
case "Admin": return new String[][]{{"students","Student Management"},{"teachers","Teacher Management"},{"parents","Parent Management"},{"classes","Class Management"},{"subjects","Subject Management"},{"markattendance","Attendance Management"},{"managefees","Fee Management"},{"salary","Salary Management"},{"exams","Exam Management"},{"marks","Result Management"},{"managetimetable","Timetable Management"},{"notices","Notice Board"},{"applications","Admission Management"},{"staff","Staff Management"},{"reports","Reports"},{"managelibrary","Library Management"},{"managetransport","Transport Management"},{"roles","User Roles"},{"settings","System Settings"},{"directory","Student Directory"},{"admin","Content Management"},{"gallery","Events & Gallery"},{"profile","Profile"},{"insights","Performance Analysis"},{"assistant","School Assistant"}};
case "Parent": return new String[][]{{"profile","Child Profile"},{"attendance","Attendance"},{"results","Results"},{"fees","Fee Details"},{"challan","Fee Challan"},{"timetable","Timetable"},{"homework","Homework"},{"assignmentstatus","Assignment Status"},{"notices","Notifications"},{"leave","Leave Application"},{"chat","Teacher Communication"},{"insights","Progress Report"},{"gallery","Events"},{"transport","Transport Tracking"},{"assistant","School Assistant"}};
case "Guest": return new String[][]{{"notices","Notices"},{"gallery","Events & Gallery"},{"careers","Careers"},{"contact","Campus Contact"},{"profile","Profile"}};
default:return new String[0][0];}}
static boolean allowed(String role,String key){
if(Arrays.asList("home","search","academic","profile").contains(key))return Arrays.asList("Guest","Student","Teacher","Parent","Admin").contains(role);
if(key.equals("attendance")||key.equals("results"))return !role.equals("Guest") && !role.isEmpty();
if(key.equals("admission"))return role.equals("Guest");
if(key.equals("notice"))return allowed(role,"notices"); if(key.equals("event"))return allowed(role,"gallery");
if(key.equals("subject")||key.equals("chapter"))return allowed(role,"syllabus");
if(key.equals("noticeform")||key.equals("eventform"))return role.equals("Admin");
for(String[] item:features(role))if(item[0].equals(key))return true;return false;}
static String title(String role,String key){for(String[] item:features(role))if(item[0].equals(key))return item[1];return key;}
}