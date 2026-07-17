package com.learningnote.api;
import com.learningnote.api.dto.*; import com.learningnote.domain.*; import com.learningnote.service.TemplateService;
import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.data.web.PageableDefault; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping({"/api/content-templates","/api/templates"})
public class TemplateController {
 private final TemplateService service; public TemplateController(TemplateService service){this.service=service;}
 @GetMapping PageResponse<TemplateResponse> list(@RequestParam(required=false)TemplateEditorContext editorContext,@RequestParam(required=false)TemplateContentType contentType,@RequestParam(required=false)TemplateScope scope,@RequestParam(required=false)TemplateStatus status,@RequestParam(required=false)Boolean isDefault,@RequestParam(required=false)String keyword,@PageableDefault(size=20,sort="updatedAt",direction=Sort.Direction.DESC)Pageable page){return PageResponse.from(service.search(editorContext,contentType,scope,status,isDefault,keyword,page));}
 @GetMapping("/available") AvailableTemplatesResponse available(@RequestParam TemplateEditorContext editorContext,@RequestParam(defaultValue="MARKDOWN") TemplateContentType contentType){return service.available(editorContext,contentType);}
 @GetMapping("/{id}") TemplateResponse get(@PathVariable long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) TemplateResponse create(@Valid @RequestBody TemplateRequest r){return service.create(r);}
 @PostMapping("/from-content") @ResponseStatus(HttpStatus.CREATED) TemplateResponse createFromContent(@Valid @RequestBody CreateTemplateFromContentRequest r){return service.createFromContent(r);}
 @PutMapping("/{id}") TemplateResponse update(@PathVariable long id,@Valid @RequestBody TemplateRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){service.delete(id);}
 @PatchMapping("/{id}/archive") TemplateResponse archive(@PathVariable long id){return service.archive(id);}
 @PatchMapping("/{id}/restore") TemplateResponse restore(@PathVariable long id){return service.restore(id);}
 @PostMapping("/{id}/duplicate") @ResponseStatus(HttpStatus.CREATED) TemplateResponse duplicate(@PathVariable long id,@Valid @RequestBody(required=false) DuplicateTemplateRequest r){return service.duplicate(id,r);}
 @PatchMapping("/{id}/set-default") TemplateResponse setDefault(@PathVariable long id){return service.setDefault(id);}
 @PostMapping("/{id}/set-default") TemplateResponse setDefaultPost(@PathVariable long id){return service.setDefault(id);}
 @PatchMapping("/{id}/unset-default") TemplateResponse unsetDefault(@PathVariable long id){return service.unsetDefault(id);}
 @PostMapping("/{id}/apply") TemplateApplyResponse apply(@PathVariable long id,@RequestBody(required=false)TemplateApplyRequest r){return service.apply(id,r);}
 @PostMapping("/{id}/use") @ResponseStatus(HttpStatus.NO_CONTENT) void use(@PathVariable long id){service.recordUsage(id);}
}
