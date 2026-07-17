package com.learningnote.repository;
import com.learningnote.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface TemplateRepository extends JpaRepository<Template,Long> {
 @Query("""
 select t from Template t where (t.scope= com.learningnote.domain.TemplateScope.SYSTEM or t.user=:user)
 and (:editorContext is null or t.editorContext=:editorContext) and (:contentType is null or t.contentType=:contentType)
 and (:scope is null or t.scope=:scope) and (:status is null or t.status=:status)
 and (:defaultTemplate is null or t.defaultTemplate=:defaultTemplate)
 and (coalesce(trim(:keyword),'')='' or lower(t.name) like lower(concat('%',trim(:keyword),'%')) or lower(coalesce(t.description,'')) like lower(concat('%',trim(:keyword),'%')))
 """)
 Page<Template> search(User user,TemplateEditorContext editorContext,TemplateContentType contentType,TemplateScope scope,TemplateStatus status,Boolean defaultTemplate,String keyword,Pageable pageable);
 @Query("select t from Template t where (t.scope=com.learningnote.domain.TemplateScope.SYSTEM or t.user=:user) and (t.editorContext=:editorContext or t.editorContext=com.learningnote.domain.TemplateEditorContext.GENERIC) and t.contentType=:contentType and t.status=com.learningnote.domain.TemplateStatus.ACTIVE order by t.defaultTemplate desc,t.lastUsedAt desc nulls last,t.usageCount desc,t.updatedAt desc")
 List<Template> available(User user,TemplateEditorContext editorContext,TemplateContentType contentType);
 Optional<Template> findByIdAndUser(Long id,User user);
 Optional<Template> findByIdAndScope(Long id,TemplateScope scope);
 List<Template> findByUserAndEditorContextAndDefaultTemplateTrue(User user,TemplateEditorContext editorContext);
}
