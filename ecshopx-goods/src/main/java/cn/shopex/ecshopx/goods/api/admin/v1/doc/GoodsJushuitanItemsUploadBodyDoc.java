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
 * 仅 OpenAPI 文档；聚水潭上传商品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code JushuitanController.uploadItems}：AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver
 * （application/json 时 query + body 合并，body 覆盖同名键；非 JSON 取 body，无 body 取 query/form；Activated 选店 distributor_id 注入）；
 * company_id 经 JWT readRequiredLong（缺失/非数字 → UnauthorizedException，类级 unauthorized=true → 真实 401 包装 401001）。
 * **仅读取 3 键**：item_id（merged 优先、query 兜底；有效值 → parsePositiveLong，非数字 → 真实 500，无正数校验；
 * 缺省 → 增量模式：Redis 游标 JushuitanLastUploadTime:sha1(companyId) → updated_gte）；
 * item_type（**仅 body**，trim，缺省 normal；pointsmall → 积分商城分支）；
 * distributor_id（仅 distributor 操作员；query 串 → body → 绑定参数(>0) 优先；body 非数字回落 0；
 * query 经 @RequestParam Integer 绑定，非数字/越界 → 真实 400「参数类型错误: distributor_id」；
 * >0 → 店铺须绑定 jst_shop_id，否则包装 422「店铺没有绑定聚水潭ERP门店」）。其余键不读取。
 * 固定过滤：item_type=normal（基础）、is_default_true、audit_status=approved；
 * 分支：distributor 操作员 + platform/standard 模式 → 店铺关联查询；否则 items 表 item_id 倒序每页 100 同步分页。
 */
@Schema(
		name = "GoodsJushuitanItemsUploadBody",
		description = "聚水潭上传商品入参（仅 item_id/item_type/distributor_id 被读取；JSON 时同名 query 键被 body 覆盖）")
public class GoodsJushuitanItemsUploadBodyDoc {

	@Schema(
			description =
					"商品 ID（可选；单值；merged 优先、query 兜底；非数字 → 真实 500（无正数校验）；"
							+ "缺省 → 增量模式：按 Redis 上次上传时间游标过滤 updated_gte，完成后游标更新为当前秒）",
			example = "101")
	public Object item_id;

	@Schema(
			description = "商品类型（可选；**仅 body 读取**；trim；缺省 normal；pointsmall → 积分商城商品分支）",
			example = "normal")
	public String item_type;

	@Schema(
			description =
					"店铺 ID（可选；仅 distributor 操作员生效；query 串 → body → 绑定参数(>0) 优先；body 非数字回落 0；"
							+ "query 非数字/越界 → 真实 400「参数类型错误: distributor_id」（Integer 绑定）；"
							+ ">0 → 店铺须绑定聚水潭 ERP 门店（jst_shop_id），否则包装 422「店铺没有绑定聚水潭ERP门店」）",
			example = "1")
	public Object distributor_id;
}