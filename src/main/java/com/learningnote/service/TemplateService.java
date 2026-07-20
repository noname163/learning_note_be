package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.*;
import com.learningnote.domain.*;
import com.learningnote.repository.TemplateRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @Transactional
public class TemplateService {
 private final CurrentUserService current; private final TemplateRepository templates; private final TemplateVariableResolver resolver;
 public TemplateService(CurrentUserService current,TemplateRepository templates,TemplateVariableResolver resolver){this.current=current;this.templates=templates;this.resolver=resolver;}
 public Page<TemplateResponse> search(TemplateEditorContext editorContext,TemplateContentType contentType,TemplateScope scope,TemplateStatus status,Boolean isDefault,String keyword,Pageable pageable){return templates.search(current.user(),editorContext,contentType,scope,status,isDefault,keyword,pageable).map(this::response);}
 public AvailableTemplatesResponse available(TemplateEditorContext editorContext,TemplateContentType contentType){return new AvailableTemplatesResponse(editorContext,templates.available(current.user(),editorContext,contentType).stream().map(this::response).toList());}
 public TemplateResponse get(long id){return response(accessible(id));}
 public TemplateResponse create(TemplateRequest request){User user=current.user();Template t=new Template(user,request.editorContext(),request.name().trim());update(t,request);templates.save(t);applyDefaultFlag(t,request.isDefault());return response(t);}
 public TemplateResponse createFromContent(CreateTemplateFromContentRequest request){Template t=new Template(current.user(),request.editorContext(),request.name().trim());t.update(request.name().trim(),request.description(),request.contentType(),request.editorType(),request.editorContext(),request.content());return response(templates.save(t));}
 public TemplateResponse update(long id,TemplateRequest request){Template t=owned(id);update(t,request);applyDefaultFlag(t,request.isDefault());return response(t);}
 public void delete(long id){Template t=owned(id);t.setDefaultTemplate(false);templates.delete(t);}
 public TemplateResponse archive(long id){Template t=owned(id);t.archive();return response(t);}
 public TemplateResponse restore(long id){Template t=owned(id);t.restore();return response(t);}
 public TemplateResponse duplicate(long id,DuplicateTemplateRequest request){Template source=accessible(id);String name=request!=null&&request.name()!=null&&!request.name().isBlank()?request.name().trim():"Copy of "+source.getName();Template copy=new Template(current.user(),source.getEditorContext(),name);copy.update(copy.getName(),source.getDescription(),source.getContentType(),source.getEditorType(),source.getEditorContext(),source.getContent());copy.setDefaultTemplate(false);return response(templates.save(copy));}
 public TemplateResponse setDefault(long id){Template target=owned(id);if(target.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Archived template cannot be default");templates.findByUserAndEditorContextAndDefaultTemplateTrue(current.user(),target.getEditorContext()).forEach(t->t.setDefaultTemplate(false));target.setDefaultTemplate(true);return response(target);}
 public TemplateResponse unsetDefault(long id){Template target=owned(id);target.setDefaultTemplate(false);return response(target);}
 public TemplateApplyResponse apply(long id,TemplateApplyRequest request){Template t=accessible(id);if(t.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Archived template cannot be applied");var content=resolver.resolve(t.getContent(),request==null?null:request.variables(),current.user());return new TemplateApplyResponse(t.getId(),t.getContentType(),t.getEditorType(),t.getEditorContext(),content.value(),content.warnings());}
 public void recordUsage(Long id){if(id==null)return;Template t=accessible(id);if(t.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Archived template cannot be used");t.used();}
 public TemplateResponse createFromNote(Note note,CreateTemplateFromExistingRequest request){Template t=new Template(current.user(),TemplateEditorContext.NOTE_CONTENT,request.name().trim());t.update(t.getName(),request.description(),TemplateContentType.MARKDOWN,TemplateEditorContext.NOTE_CONTENT,request.removeExistingContent()?"":Objects.toString(note.getContent(),""));return response(templates.save(t));}
 public TemplateResponse createFromTopic(LearningTopic topic,CreateTemplateFromExistingRequest request){Template t=new Template(current.user(),TemplateEditorContext.TOPIC_DESCRIPTION,request.name().trim());t.update(t.getName(),request.description(),TemplateContentType.MARKDOWN,TemplateEditorContext.TOPIC_DESCRIPTION,request.removeExistingContent()?"":Objects.toString(topic.getDescription(),""));return response(templates.save(t));}
 private void update(Template t,TemplateRequest r){t.update(r.name().trim(),r.description(),r.contentType(),r.editorType(),r.editorContext(),r.content());}
 private void applyDefaultFlag(Template t,Boolean isDefault){if(Boolean.TRUE.equals(isDefault))setDefault(t.getId());else if(Boolean.FALSE.equals(isDefault))t.setDefaultTemplate(false);}
 private Template accessible(long id){return templates.findByIdAndUser(id,current.user()).or(()->templates.findByIdAndScope(id,TemplateScope.SYSTEM)).orElseThrow(()->new ResourceNotFoundException("Template not found"));}
 private Template owned(long id){return templates.findByIdAndUser(id,current.user()).orElseThrow(()->new ResourceNotFoundException("Template not found"));}
 private TemplateResponse response(Template t){return new TemplateResponse(t.getId(),t.getScope(),t.getStatus(),t.getName(),t.getDescription(),t.getContentType(),t.getEditorType(),t.getEditorContext(),t.getContent(),t.isDefaultTemplate(),t.getUsageCount(),t.getLastUsedAt(),t.getCreatedAt(),t.getUpdatedAt());}
}
