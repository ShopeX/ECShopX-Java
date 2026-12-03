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
 * 仅 OpenAPI 文档；添加物品成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ThingsController.createThings:175）。data 为新建物品行（**复用 OneCodeThingsListRow**，恒 10 键；
 * ThingsRowMapSupport.toThingRowMap；**price 输出单位为分**；batch_total_count/quantity 域缺省 0）。
 * 服务（@Transactional rollbackFor=Exception，ThingsAddService.addThings:34-50）：INSERT onecode_things（无重名检查）。
 * 副作用：上述 INSERT + 操作日志 addLogs（log_type=operator；异常吞掉）。
 * @Activated(routeAlias="onecode.things.create")。
 */
@Schema(name = "OneCodeThingsCreateSuccessEnvelope")
public class OneCodeThingsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建物品行（恒 10 键，复用列表行结构；price 单位分）")
	public OneCodeThingsListRowDoc data;
}