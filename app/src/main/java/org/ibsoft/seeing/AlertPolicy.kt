package org.ibsoft.seeing

internal object AlertPolicy {
 const val HORIZON=12*60*60*1000L
 const val LEAD=30*60*1000L
 fun valid(now:Long,readAt:Long,start:Long,end:Long):Boolean =
  readAt>0 && now>=readAt && now-readAt<=HORIZON && start>=readAt &&
  start-readAt<=HORIZON && end>start && end-start<=HORIZON && now<end
 fun trigger(now:Long,start:Long)=maxOf(now,start-LEAD)
}
