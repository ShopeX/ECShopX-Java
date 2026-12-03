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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新物品成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ThingsController.updateThings:1043）。data 为**更新后重载**的物品行（复用 OneCodeThingsListRow，恒 10 键；
 * ThingsRowMapSupport.toThingRowMap；**price 输出单位为分**；intro 反映库内实际值）。
 * 服务（ThingsUpdateService.updateThings:41-84，TransactionTemplate）：selectById 查无 → 422「数据不存在」；
 * company 不符 → 422「请确认您的物品信息后再提交.」；intro 键缺失 → BadRequest「缺少必填字段: intro」（嵌入 422）；
 * UPDATE thing_name/pic/price/updated（+intro 仅非空白）WHERE thing_id AND company_id，0 行/重载查无 → 422「未查询到更新数据」。
 * 副作用：上述 UPDATE + 操作日志 addLogs（log_type=operator；异常吞掉）。
 * @Activated(routeAlias="onecode.things.update")。
 */
@Schema(name = "OneCodeThingsUpdateSuccessEnvelope")
public class OneCodeThingsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后重载的物品行（恒 10 键，复用列表行结构；price 单位分）")
	public OneCodeThingsListRowDoc data;
}