package com.cfs.demo.repository;

import com.cfs.demo.model.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(Long showId); // Find show seats by show ID

    List<ShowSeat> findByShowIdAndStatus(Long showId, String status); // Find show seats by show ID and status

    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = :newStatus where s.id in :ids and s.show.id = :showId and s.status = :expectedStatus")
    int lockSeatsByIdsAndShowId(@Param("ids") List<Long> ids,
                                @Param("showId") Long showId,
                                @Param("newStatus") String newStatus,
                                @Param("expectedStatus") String expectedStatus);

}
