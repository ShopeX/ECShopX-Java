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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；保存限购商品请求体（POST /limit_items_save，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 LimitSaleItemUploadService.saveLimitItems（@Transactional）。
 * **company_id 由控制器 JWT 覆盖；use_bound 被控制器强制 "normal"（客户端传值无效，落库 item_type 恒 normal）**。
 * 分批导入：page=1 重置 error_desc 并写 total_item_num=total_count；page>1 追加既有错误（错误列表上限 101 条）。
 */
@Schema(name = "PromotionsLimitItemsSaveBody")
public class PromotionsLimitItemsSaveBodyDoc {

	@Schema(description = "限购活动 ID（**必填数字**；缺失/非数字 → 422「活动ID不能为空」；id+company 查无 → 422「未查询到更新数据」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object limit_id;

	@Schema(description = "限购数量数据（**必填**；二维数组 [[店铺码,商品货号,限购数量],...]，JSON 字符串或数组均可；"
			+ "缺失/空白 → 422「限购数量数据不能为空」；解析失败/空数组 → 422「限购数量解析错误！」；"
			+ "逐行软校验：店铺码/货号无法识别、数量非 1-9999 整数、同时段商品已限购 → 记入 error_desc 跳过该行，**不中断整体**）",
			example = "[[\"S001\",\"BN1001\",2],[\"S002\",\"BN1002\",5]]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object item_data;

	@Schema(description = "导入商品总数（**必填 ≥1 整数**（小数/＜1/超 int → 422「总数必须大于等于1」）；仅 page=1 时写入 total_item_num）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer total_count;

	@Schema(description = "当前批页码（**必填 ≥1 整数**；否则 422「页码必须大于等于1」；决定行号偏移 (page-1)*page_size 与错误累计方式）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer page;

	@Schema(description = "每批条数（**必填 ≥1 整数**；否则 422「分页大小必须大于等于1」；valid_item_num=(page-1)*page_size+本批行数）",
			example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer page_size;
}