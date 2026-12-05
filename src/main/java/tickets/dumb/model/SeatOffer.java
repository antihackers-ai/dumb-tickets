package tickets.dumb.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SeatOffer {

    private static final String ROWS = "ABCDEFGHJKLMNP";

    private final PriceTier tier;
    private final int zone;
    private final String section;
    private final String seatRow;
    private final int available;

    public SeatOffer(PriceTier tier, int zone, String section, String seatRow, int available) {
        this.tier = tier;
        this.zone = zone;
        this.section = section;
        this.seatRow = seatRow;
        this.available = available;
    }

    public static List<SeatOffer> forEvent(Event event) {
        List<SeatOffer> offers = new ArrayList<>();
        List<PriceTier> tiers = event.getTiers();
        for (int tierIndex = 0; tierIndex < tiers.size(); tierIndex++) {
            PriceTier tier = tiers.get(tierIndex);
            String prefix = tier.getSectionPrefix();
            boolean numbered = prefix.chars().allMatch(Character::isDigit);
            int count = numbered ? 3 : 2;
            for (int offerIndex = 0; offerIndex < count; offerIndex++) {
                String section = numbered ? String.valueOf(Integer.parseInt(prefix) + offerIndex * 3 - 2) : prefix;
                String seatRow = String.valueOf(ROWS.charAt((tierIndex * 3 + offerIndex * 5) % ROWS.length()));
                int available = Math.min(tier.getRemaining(), 2 + (tierIndex * 7 + offerIndex * 3) % 9);
                offers.add(new SeatOffer(tier, Math.min(tierIndex, 3), section, seatRow, available));
            }
        }
        return offers;
    }

    public BigDecimal getPrice() {
        return tier.getPrice().add(tier.getServiceFee());
    }

    public PriceTier getTier() {
        return tier;
    }

    public int getZone() {
        return zone;
    }

    public String getSection() {
        return section;
    }

    public String getSeatRow() {
        return seatRow;
    }

    public int getAvailable() {
        return available;
    }
}
