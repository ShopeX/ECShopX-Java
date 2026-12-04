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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取门店默认排班成功信封（标准 ApiResult，WorkShiftListService.getDefaultWorkShiftRootForApi）。
 * data 双形态：命中 → 根 Map（星期键 → {typeId}，存储 JSON/PHP 序列化解析）；**查无/数据空白/解析为空 → 空数组 []**。
 * 只读单行 SELECT；解析异常在 codec 内吞掉返回空 Map（→ []）。@Activated(routeAlias="shift.default.getlist")。
 */
@Schema(name = "DefaultWorkShiftGetSuccessEnvelope")
public class DefaultWorkShiftGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中 → 星期键控根 Map；查无/空 → 空数组 []",
			oneOf = {DefaultWorkShiftGetRootDoc.class, java.util.List.class})
	public Object data;
}
