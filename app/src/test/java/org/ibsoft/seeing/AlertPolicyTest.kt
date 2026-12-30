package org.ibsoft.seeing
import org.junit.Assert.*
import org.junit.Test
class AlertPolicyTest {
 @Test fun expiredAndPastWindowsAreRejected(){val read=100000000L;val start=read+3600000;val end=start+3600000;assertTrue(AlertPolicy.valid(read,read,start,end));assertFalse(AlertPolicy.valid(end,read,start,end));assertFalse(AlertPolicy.valid(read+AlertPolicy.HORIZON+1,read,start,end));assertFalse(AlertPolicy.valid(read-1,read,start,end));assertFalse(AlertPolicy.valid(read,read,read+AlertPolicy.HORIZON+1,read+AlertPolicy.HORIZON+3600000))}
 @Test fun reminderLeadIsBounded(){assertEquals(2000000L,AlertPolicy.trigger(1000000,3800000));assertEquals(1000000L,AlertPolicy.trigger(1000000,1500000))}
}
