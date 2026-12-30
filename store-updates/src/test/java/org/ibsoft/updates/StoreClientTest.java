package org.ibsoft.updates;
import org.json.JSONObject;
import org.junit.Test;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.junit.Assert.*;
public class StoreClientTest {
 private static final String ID="a".repeat(64), SIGNER="b".repeat(64);
 private JSONObject row(String pkg,long code,int sdk,String signer)throws Exception{return new JSONObject().put("id",ID).put("package_id",pkg).put("version_name","1.0.1").put("version_code",code).put("min_android",sdk).put("signing_fingerprint",signer);}
 @Test public void newerCompatibleReleaseIsOffered()throws Exception{assertEquals("available",new Release(row("org.test.app",2,26,SIGNER)).status("org.test.app",1,33,Set.of(SIGNER)));}
 @Test public void sameVersionAndDowngradeAreNeverOffered()throws Exception{Release r=new Release(row("org.test.app",2,26,SIGNER));assertEquals("current",r.status("org.test.app",2,33,Set.of(SIGNER)));assertEquals("current",r.status("org.test.app",3,33,Set.of(SIGNER)));}
 @Test public void wrongPackageSignerAndAndroidAreRejected()throws Exception{Release r=new Release(row("org.test.app",2,35,SIGNER));assertEquals("invalid",r.status("org.other.app",1,35,Set.of(SIGNER)));assertEquals("android",r.status("org.test.app",1,33,Set.of(SIGNER)));assertEquals("signature",r.status("org.test.app",1,35,Set.of("c".repeat(64))));}
 @Test public void longVersionCodesAreNotTruncated()throws Exception{assertEquals("available",new Release(row("org.test.app",5_000_000_000L,26,SIGNER)).status("org.test.app",4_000_000_000L,33,Set.of(SIGNER)));}
 @Test public void listingDiscoveryMatchesPackageNotName()throws Exception{StoreClient c=new StoreClient(path->"{\"items\":["+row("org.other.app",999,26,SIGNER)+","+row("org.test.app",2,26,SIGNER)+"],\"has_more\":false}");assertEquals("org.test.app",c.find("org.test.app","").packageId);}
 @Test public void missingListingIsNotUpToDate()throws Exception{assertNull(new StoreClient(path->"{\"items\":[],\"has_more\":false}").find("org.test.app",""));}
 @Test public void paginationAndCachedIdWork()throws Exception{List<String> paths=new ArrayList<>();StoreClient c=new StoreClient(path->{paths.add(path);return path.endsWith("page=1")?"{\"items\":[],\"has_more\":true}":"{\"items\":["+row("org.test.app",2,26,SIGNER)+"],\"has_more\":false}";});assertNotNull(c.find("org.test.app",""));assertEquals(2,paths.size());StoreClient cached=new StoreClient(path->{assertEquals("/api/v1/apps/"+ID,path);return row("org.test.app",2,26,SIGNER).toString();});assertNotNull(cached.find("org.test.app",ID));}
 @Test public void withdrawnIdFallsBackToDiscovery()throws Exception{StoreClient c=new StoreClient(path->{if(path.endsWith(ID))throw new StoreClient.HttpError(404);return "{\"items\":[],\"has_more\":false}";});assertNull(c.find("org.test.app",ID));}
 @Test public void rateLimitDoesNotTriggerMoreRequests()throws Exception{List<String> paths=new ArrayList<>();try{new StoreClient(path->{paths.add(path);throw new StoreClient.HttpError(429);}).find("org.test.app",ID);fail();}catch(StoreClient.HttpError e){assertEquals(429,e.status);}assertEquals(1,paths.size());}
 @Test public void wrongCachedPackageFailsClosed()throws Exception{try{new StoreClient(path->row("org.other.app",2,26,SIGNER).toString()).find("org.test.app",ID);fail();}catch(IOException expected){assertEquals("Package mismatch",expected.getMessage());}}
 @Test public void maliciousListingIdIsRejected()throws Exception{try{new Release(row("org.test.app",2,26,SIGNER).put("id","https://evil.invalid"));fail();}catch(org.json.JSONException expected){assertNotNull(expected);}}
 @Test public void unencryptedTransportIsRejected()throws Exception{try{StoreClient.request(new URL("http://localhost:1234"));fail();}catch(IOException expected){assertEquals("HTTPS required",expected.getMessage());}}
 @Test public void catalogueTraversalIsBounded()throws Exception{List<String> paths=new ArrayList<>();try{new StoreClient(path->{paths.add(path);return "{\"items\":[],\"has_more\":true}";}).find("org.test.app","");fail();}catch(IOException expected){assertEquals(4,paths.size());}}
}
