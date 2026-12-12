package com.kdss.portal;
public final class AttendanceMath {private AttendanceMath(){} public static int percent(int present,int absent){if(present<0||absent<0)throw new IllegalArgumentException("Negative attendance count");long total=(long)present+absent;return total==0?-1:(int)Math.round(100.0*present/total);}}
