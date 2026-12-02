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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分账开关请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayEnterapplyController.openSplit}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）。
 * {@code HfpayEnterapplyOpenSplitService.openSplit}（distribution 实现，经 common Port）——**仅读取 2 键**：
 * distributor_id（null/空白/非数字 → 0 宽松回落；Number → long）；
 * is_open（**仅字符串 "true"/"false"（大小写敏感）写入店铺补丁**；boolean/其他值忽略；
 * 字符串 "true" 且 company_id+distributor_id 无 hfpay_enterapply 行 → 插入初始行 apply_type=1/status=1）。
 * 前置：公司分账基础配置 hfpay_ledger_config.is_open=true（否则包装 422「请先在分账及结算-基础配置中开启分账」）。
 * 更新经 {@code DistributorUpdateOrchestrator.update}（事务）：店铺行不存在 → 包装 422「请确认修改数据是否正确」；
 * 仅更新 is_open 列；afterCommit 派发 distributionEditEvent/distributorUpdateEvent。其余请求键不读取。
 */
@Schema(
		name = "HfpayEnterapplyOpenSplitBody",
		description = "店铺分账开关入参（仅 distributor_id/is_open 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class HfpayEnterapplyOpenSplitBodyDoc {

	@Schema(
			description = "店铺 ID（可选；null/空白/非数字 → 0 宽松回落不报错；Number/数字串 → long；店铺行不存在 → 包装 422「请确认修改数据是否正确」）",
			example = "1")
	public Object distributor_id;

	@Schema(
			description =
					"分账开关（可选；**仅字符串 \"true\"/\"false\"（大小写敏感）生效**；boolean/其他值忽略不写补丁；"
							+ "\"true\" 且无入驻行 → 插入初始 hfpay_enterapply（apply_type=1/status=1）；公司分账基础配置未开启 → 包装 422）",
			example = "true")
	public Object is_open;
}