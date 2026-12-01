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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加分类成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ItemsCategoryController.createCategory）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ItemsCategorySaveService.saveItemsCategory}（@Transactional）：递归 INSERT/UPDATE items_category
 * （level/parent_id/path 计算，path 回写）；**事务提交后**发布分类新增 dispatch + 数云开放平台分类同步（2/3 级节点）。
 * 本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult（见 GoodsCategoryCreatePlainFailEnvelope）。
 * @Activated(routeAlias="goods.category.create")。
 */
@Schema(name = "GoodsCategoryCreateSuccessEnvelope")
public class GoodsCategoryCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public GoodsCategoryCreateDataDoc data;

	@Schema(name = "GoodsCategoryCreateData")
	public static class GoodsCategoryCreateDataDoc {

		@Schema(description = "操作是否成功（保存完成固定 true）", example = "true")
		public Boolean status;
	}
}