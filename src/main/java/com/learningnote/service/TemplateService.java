package com.learningnote.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
 private final CurrentUserService current; private final TemplateRepository templates; private final ObjectMapper json; private final TemplateVariableResolver resolver;
 public TemplateService(CurrentUserService current,TemplateRepository templates,ObjectMapper json,TemplateVariableResolver resolver){this.current=current;this.templates=templates;this.json=json;this.resolver=resolver;}
 public Page<TemplateResponse> search(TemplateType type,TemplateScope scope,TemplateStatus status,String keyword,Pageable pageable){return templates.search(current.user(),type,scope,status,keyword,pageable).map(this::response);}
 public List<TemplateResponse> available(TemplateType type){return templates.available(current.user(),type).stream().map(this::response).toList();}
 public TemplateResponse get(long id){return response(accessible(id));}
 public TemplateResponse create(TemplateRequest request){User user=current.user();Template t=new Template(user,request.templateType(),request.name().trim());update(t,request);return response(templates.save(t));}
 public TemplateResponse update(long id,TemplateRequest request){Template t=owned(id);if(t.getType()!=request.templateType())throw new IllegalArgumentException("Template type cannot be changed");update(t,request);return response(t);}
 public void delete(long id){templates.delete(owned(id));}
 public TemplateResponse archive(long id){Template t=owned(id);t.archive();return response(t);}
 public TemplateResponse restore(long id){Template t=owned(id);t.restore();return response(t);}
 public TemplateResponse duplicate(long id){Template source=accessible(id);Template copy=new Template(current.user(),source.getType(),"Copy of "+source.getName());copy.update(copy.getName(),source.getDescription(),source.getTitleTemplate(),source.getContentTemplate(),source.getDefaultValuesJson());return response(templates.save(copy));}
 public TemplateResponse setDefault(long id){Template target=owned(id);if(target.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Archived template cannot be default");templates.findByUserAndTypeAndDefaultTemplateTrue(current.user(),target.getType()).forEach(t->t.setDefaultTemplate(false));target.setDefaultTemplate(true);return response(target);}
 public TemplateApplyResponse apply(long id,TemplateApplyRequest request){Template t=accessible(id);if(t.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Archived template cannot be applied");var title=resolver.resolve(t.getTitleTemplate(),request==null?null:request.variables(),current.user());var content=resolver.resolve(t.getContentTemplate(),request==null?null:request.variables(),current.user());List<String>warnings=new ArrayList<>(title.warnings());warnings.addAll(content.warnings());return new TemplateApplyResponse(t.getId(),t.getType(),title.value(),content.value(),read(t.getDefaultValuesJson()),warnings.stream().distinct().toList());}
 public void recordUsage(Long id,TemplateType expected){if(id==null)return;Template t=accessible(id);if(t.getType()!=expected||t.getStatus()!=TemplateStatus.ACTIVE)throw new IllegalArgumentException("Template cannot be used for this resource");t.used();}
 public TemplateResponse createFromNote(Note note,CreateTemplateFromExistingRequest request){Template t=new Template(current.user(),TemplateType.NOTE,request.name().trim());ObjectNode defaults=json.createObjectNode();defaults.put("difficulty",note.getDifficulty().name());defaults.putPOJO("tags",note.getTags().stream().map(Tag::getName).toList());defaults.put("summary",request.removeExistingContent()?"":Objects.toString(note.getSummary(),""));defaults.put("sourceUrl",Objects.toString(note.getSourceUrl(),""));t.update(t.getName(),request.description(),request.removeExistingContent()?"":note.getTitle(),request.removeExistingContent()?"":note.getContent(),write(defaults));return response(templates.save(t));}
 public TemplateResponse createFromTopic(LearningTopic topic,CreateTemplateFromExistingRequest request){Template t=new Template(current.user(),TemplateType.TOPIC,request.name().trim());ObjectNode defaults=json.createObjectNode();defaults.put("priority",topic.getPriority().name());defaults.put("status",topic.getStatus().name());t.update(t.getName(),request.description(),request.removeExistingContent()?"":topic.getTitle(),request.removeExistingContent()?"":topic.getDescription(),write(defaults));return response(templates.save(t));}
 private void update(Template t,TemplateRequest r){t.update(r.name().trim(),r.description(),r.titleTemplate(),r.contentTemplate(),write(r.defaultValues()==null?json.createObjectNode():r.defaultValues()));}
 private Template accessible(long id){return templates.findByIdAndUser(id,current.user()).or(()->templates.findByIdAndScope(id,TemplateScope.SYSTEM)).orElseThrow(()->new ResourceNotFoundException("Template not found"));}
 private Template owned(long id){return templates.findByIdAndUser(id,current.user()).orElseThrow(()->new ResourceNotFoundException("Template not found"));}
 private TemplateResponse response(Template t){return new TemplateResponse(t.getId(),t.getType(),t.getScope(),t.getStatus(),t.getName(),t.getDescription(),t.getTitleTemplate(),t.getContentTemplate(),read(t.getDefaultValuesJson()),t.isDefaultTemplate(),t.getUsageCount(),t.getLastUsedAt(),t.getCreatedAt(),t.getUpdatedAt());}
 private JsonNode read(String value){try{return json.readTree(value==null?"{}":value);}catch(JsonProcessingException e){return json.createObjectNode();}}
 private String write(JsonNode value){try{return json.writeValueAsString(value);}catch(JsonProcessingException e){throw new IllegalArgumentException("Default values must be valid JSON");}}
}
