package com.learningnote.repository;
import com.learningnote.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface TemplateRepository extends JpaRepository<Template,Long> {
 @Query("""
 select t from Template t where (t.scope= com.learningnote.domain.TemplateScope.SYSTEM or t.user=:user)
 and (:type is null or t.type=:type) and (:scope is null or t.scope=:scope) and (:status is null or t.status=:status)
 and (coalesce(trim(:keyword),'')='' or lower(t.name) like lower(concat('%',trim(:keyword),'%')) or lower(coalesce(t.description,'')) like lower(concat('%',trim(:keyword),'%')))
 """)
 Page<Template> search(User user,TemplateType type,TemplateScope scope,TemplateStatus status,String keyword,Pageable pageable);
 @Query("select t from Template t where (t.scope=com.learningnote.domain.TemplateScope.SYSTEM or t.user=:user) and t.type=:type and t.status=com.learningnote.domain.TemplateStatus.ACTIVE order by t.defaultTemplate desc,t.usageCount desc,t.updatedAt desc")
 List<Template> available(User user,TemplateType type);
 Optional<Template> findByIdAndUser(Long id,User user);
 Optional<Template> findByIdAndScope(Long id,TemplateScope scope);
 List<Template> findByUserAndTypeAndDefaultTemplateTrue(User user,TemplateType type);
}
