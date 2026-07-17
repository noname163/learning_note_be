package com.learningnote.api;
import com.learningnote.api.dto.*; import com.learningnote.domain.*; import com.learningnote.service.TemplateService;
import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.data.web.PageableDefault; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/templates")
public class TemplateController {
 private final TemplateService service; public TemplateController(TemplateService service){this.service=service;}
 @GetMapping PageResponse<TemplateResponse> list(@RequestParam(required=false)TemplateType templateType,@RequestParam(required=false)TemplateScope scope,@RequestParam(required=false)TemplateStatus status,@RequestParam(required=false)String keyword,@PageableDefault(size=20,sort="updatedAt",direction=Sort.Direction.DESC)Pageable page){return PageResponse.from(service.search(templateType,scope,status,keyword,page));}
 @GetMapping("/available") List<TemplateResponse> available(@RequestParam TemplateType templateType){return service.available(templateType);}
 @GetMapping("/{id}") TemplateResponse get(@PathVariable long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) TemplateResponse create(@Valid @RequestBody TemplateRequest r){return service.create(r);}
 @PutMapping("/{id}") TemplateResponse update(@PathVariable long id,@Valid @RequestBody TemplateRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){service.delete(id);}
 @PatchMapping("/{id}/archive") TemplateResponse archive(@PathVariable long id){return service.archive(id);}
 @PatchMapping("/{id}/restore") TemplateResponse restore(@PathVariable long id){return service.restore(id);}
 @PostMapping("/{id}/duplicate") @ResponseStatus(HttpStatus.CREATED) TemplateResponse duplicate(@PathVariable long id){return service.duplicate(id);}
 @PostMapping("/{id}/set-default") TemplateResponse setDefault(@PathVariable long id){return service.setDefault(id);}
 @PostMapping("/{id}/apply") TemplateApplyResponse apply(@PathVariable long id,@RequestBody(required=false)TemplateApplyRequest r){return service.apply(id,r);}
}
