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
 * 仅 OpenAPI 文档；保存分组商品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsGroupController.saveGroupItem}：AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver
 * （application/json 时 query + body 合并，body 覆盖；非 JSON 有 body 取 body、无 body 取 query；Activated 选店 distributor_id 注入，本端点不读取）；
 * company_id 经 AdminGoodsUploadRequestMerge.readRequiredLong（缺失/非数字 → UnauthorizedException → 真实 401 包装）。
 * {@code ItemsGroupSaveGroupItemService.saveGroupItem}（事务）：rel_goods_ids 键必填（null/空白串/空集合 → 商品ID不能为空，嵌入 422）；
 * regionauth_id 必填（缺失/null/空白/非数字 → 区域ID不能为空，嵌入 422）；group_id 缺省/null/空白/\"0\"/0 → 新建分组
 * （group_key=widget-{pages_template_id 或时间戳}），否则须数字且本公司存在（否则 group_id错误）；
 * rel_goods_ids 令牌（逗号串/集合/数字；非法令牌跳过，≤0 过滤，去重）差量同步 items_group_rel_item。
 */
@Schema(
		name = "GoodsGroupItemSaveBody",
		description = "保存分组商品请求体（rel_goods_ids/regionauth_id 必填；group_id 缺省新建；JSON 时同名 query 键被 body 覆盖）")
public class GoodsGroupItemSaveBodyDoc {

	@Schema(
			description =
					"关联产品 SPU ID 列表（必填；多形态：逗号串/数组/数字；键缺省/null/空白串/空集合 → 包装 422「商品ID不能为空」；"
							+ "非法令牌跳过、≤0 过滤、去重后差量同步分组关联）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[11,12]")
	public Object rel_goods_ids;

	@Schema(
			description = "区域 ID（必填；数字/数字串；缺失/null/空白/非数字 → 包装 422「区域ID不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object regionauth_id;

	@Schema(
			description = "分组 ID（可选；缺省/null/空白/\"0\"/0 → 新建分组；非数字 → 包装 422「group_id错误」；不存在/他公司 → 包装 422「group_id错误」）",
			example = "1")
	public Object group_id;

	@Schema(
			description = "页面模板 ID（可选；仅新建分组时用作 group_key 后缀：widget-{pages_template_id}；缺省/空白 → widget-{时间戳}）",
			example = "100")
	public Object pages_template_id;
}