import com.mineempire.game.ads.AdPolicy;
public final class AdPolicyTest {
    private static void check(boolean value) { if (!value) throw new AssertionError("Ad policy failed"); }
    public static void main(String[] args) {
        long t = 3600000L;
        check(AdPolicy.eligibleInterstitial(false,false,false,0,t,0));
        check(!AdPolicy.eligibleInterstitial(true,false,false,0,t,0));
        check(!AdPolicy.eligibleInterstitial(false,true,false,0,t,0));
        check(!AdPolicy.eligibleInterstitial(false,false,true,0,t,0));
        check(!AdPolicy.eligibleInterstitial(false,false,false,5,t,0));
        check(!AdPolicy.eligibleInterstitial(false,false,false,-1,t,0));
        check(!AdPolicy.eligibleInterstitial(false,false,false,1,t,t-1));
        check(AdPolicy.eligibleInterstitial(false,false,false,1,t,t-1800000));
        check(!AdPolicy.eligibleInterstitial(false,false,false,1,t,t+1));
        check(AdPolicy.eligibleReward(14));
        check(!AdPolicy.eligibleReward(15));
        check(!AdPolicy.eligibleReward(-1));
        check(!AdPolicy.canRequestReward(0));
        check(!AdPolicy.canShowInterstitial(false,false,false,0,t,0));
        System.out.println("14 ad policy checks passed");
    }
}
