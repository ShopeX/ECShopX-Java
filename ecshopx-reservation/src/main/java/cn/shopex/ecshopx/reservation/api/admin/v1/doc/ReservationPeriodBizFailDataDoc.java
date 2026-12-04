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
 * 仅 OpenAPI 文档；获取每天预约时间段参数失败 data（message + status_code 422，无 code 键）。
 * 仅必填批校验报错；其余非法情形一律 data=[]（见 SuccessEnvelope）。
 */
@Schema(name = "ReservationPeriodBizFailData")
public class ReservationPeriodBizFailDataDoc {

	@Schema(description = "错误文案（硬编码，「，」连接末尾带「，」）：门店必填，（shopId 缺失/空白）/ 日期必填，（dateDay 缺失/空白）",
			example = "门店必填，日期必填，")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
