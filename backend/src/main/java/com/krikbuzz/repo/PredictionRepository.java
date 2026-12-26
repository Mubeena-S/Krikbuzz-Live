package com.krikbuzz.repo;
import com.krikbuzz.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PredictionRepository extends JpaRepository<Prediction,Long> {
 List<Prediction> findByMatchIdOrderByPointsDesc(String matchId);
 boolean existsByMatchIdAndUserId(String matchId,Long userId);
}
