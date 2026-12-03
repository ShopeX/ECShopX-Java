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
 * 仅 OpenAPI 文档；获取物品详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ThingsController.getThingsDetail:639）。data 为物品行（**复用 OneCodeThingsListRow**，恒 10 键；
 * ThingsRowMapSupport.toThingRowMap；**price 单位分**）。
 * 服务（ThingsDetailService.getDetail:34-44）：selectById 查无 → 422「数据不存在」；
 * company_id 不符 → ResourceException(「获取物品信息有误，请确认商品ID.」, 422)（显式嵌入 422）。
 * path 校验失败 → 422「获取物品详情出错.」（统一文案，逐字段 errors 收集后丢弃）。
 * 副作用：无（只读；**无操作日志**）。@Activated(routeAlias="onecode.things.detail")。
 */
@Schema(name = "OneCodeThingsDetailSuccessEnvelope")
public class OneCodeThingsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "物品行（恒 10 键，复用列表行结构；price 单位分）")
	public OneCodeThingsListRowDoc data;
}