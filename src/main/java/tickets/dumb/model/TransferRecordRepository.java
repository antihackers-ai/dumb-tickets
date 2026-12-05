package tickets.dumb.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRecordRepository extends JpaRepository<TransferRecord, Long> {

    List<TransferRecord> findBySenderOrRecipientOrderByTransferredAtDesc(User sender, User recipient);
}
