/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.ItemsAttributeCategoriesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-商品参数分类", description = "商品参数分类新增/列表/更新/删除（仅 item_params 商品参数使用）")
@RestController("goodsAdminV1ItemsAttributeCategories")
@RequestMapping("/api/v1/goods/attribute-categories")
public class ItemsAttributeCategoriesController {

	private final ItemsAttributeCategoriesService categoriesService;

	public ItemsAttributeCategoriesController(ItemsAttributeCategoriesService categoriesService) {
		this.categoriesService = categoriesService;
	}

	@Operation(summary = "参数分类列表", description = "返回当前公司全部参数分类：data={total_count,list}，行含 attribute_category_id/category_name/created/updated。")
	@Activated(routeAlias = "goods.attributes.list")
	@GetMapping(name = "参数分类列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(HttpServletRequest request) {
		return ResponseEntity.ok(ApiResult.ok(categoriesService.list(companyId(request))));
	}

	@Operation(summary = "新增参数分类", description = "请求体 category_name 必填非空白，同公司重名返回 422「参数分类名称不能重复」。成功 data 为新建分类行。")
	@Activated(routeAlias = "goods.attributes.add")
	@PostMapping(name = "新增参数分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		return ResponseEntity.ok(ApiResult.ok(categoriesService.create(companyId(request), stringValue(body, "category_name"))));
	}

	@Operation(summary = "修改参数分类", description = "请求体 category_name 必填非空白；分类不存在返回 422「参数分类不存在」。成功 data 为更新后分类行。")
	@Activated(routeAlias = "goods.attributes.update")
	@PutMapping(value = "/{attribute_category_id}", name = "修改参数分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(HttpServletRequest request,
			@PathVariable("attribute_category_id") String attributeCategoryId,
			@FlexibleBody(required = false) Map<String, Object> body) {
		return ResponseEntity.ok(ApiResult.ok(categoriesService.update(companyId(request), parseId(attributeCategoryId),
				stringValue(body, "category_name"))));
	}

	@Operation(summary = "删除参数分类", description = "分类下已有参数时返回 422「该分类下有参数，请先处理关联的参数」；分类不存在返回 422。成功 data={status:true}。")
	@Activated(routeAlias = "goods.attributes.delete")
	@DeleteMapping(value = "/{attribute_category_id}", name = "删除参数分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(HttpServletRequest request,
			@PathVariable("attribute_category_id") String attributeCategoryId) {
		categoriesService.delete(companyId(request), parseId(attributeCategoryId));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long parseId(String raw) {
		try {
			return Long.parseLong(raw.trim());
		} catch (Exception e) {
			throw new BadRequestException("attribute_category_id 无效");
		}
	}

	private static String stringValue(Map<String, Object> body, String key) {
		if (body == null || body.get(key) == null) {
			return null;
		}
		return body.get(key).toString();
	}

	private static long companyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new BadRequestException("company_id 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException("company_id 缺失或无效");
		}
	}
}
