package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.volume.Volume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VolumeRepository extends JpaRepository<Volume, Long> {

    List<Volume> findByNovelIdOrderByVolumeNumberAsc(Long novelId);

    Optional<Volume> findByIdAndNovelId(Long volumeId, Long novelId);

    boolean existsByNovelIdAndVolumeNumber(Long novelId, Integer volumeNumber);

    @Query("SELECT MAX(v.volumeNumber) FROM Volume v WHERE v.novel.id = :novelId")
    Integer findMaxVolumeNumber(Long novelId);

    @Query("SELECT SUM(c.wordCount) FROM Chapter c WHERE c.volume.id = :volumeId")
    Long sumWordCountByVolumeId(Long volumeId);

    @Query("SELECT COUNT(c) FROM Chapter c WHERE c.volume.id = :volumeId")
    Long countChaptersByVolumeId(Long volumeId);

    void deleteByNovelId(Long novelId);
}