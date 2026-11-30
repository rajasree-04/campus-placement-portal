package com.placement.portal.repository;
import com.placement.portal.entity.PlacementDrive;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive,Long>{
 List<PlacementDrive> findAllByOrderByDriveDateAsc();
}
