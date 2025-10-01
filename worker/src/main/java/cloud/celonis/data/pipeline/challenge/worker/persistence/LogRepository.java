package cloud.celonis.data.pipeline.challenge.worker.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {
    
    List<Log> findByJobId(Long jobId);
    
    @Query("SELECT COUNT(l) FROM Log l WHERE l.jobId = :jobId")
    long countByJobId(@Param("jobId") Long jobId);
    
    @Query("SELECT l FROM Log l WHERE l.jobId = :jobId ORDER BY l.sequenceNumber ASC")
    List<Log> findByJobIdOrderBySequenceNumber(@Param("jobId") Long jobId);
}
