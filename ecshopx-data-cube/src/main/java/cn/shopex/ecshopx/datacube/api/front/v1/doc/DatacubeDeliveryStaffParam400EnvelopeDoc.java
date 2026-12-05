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


package cn.shopex.ecshopx.datacube.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配送员统计参数失败（**真实 HTTP 400 标准 ApiResult**，badRequest=NONE）。
 * 文案：缺少必填字段: datetype / 缺少 date 参数，请与 datetype 配对传入 / date 与 datetype=y 不匹配，应为整数年份 / date 与 datetype=m 不匹配，应为 yyyy-MM 格式 / date 与 datetype=d 不匹配，无法解析为有效日期 / 缺少或非法的 datetype 参数，有效取值为 y、m、d。
 */
@Schema(name = "DatacubeDeliveryStaffParam400Envelope")
public class DatacubeDeliveryStaffParam400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（六种固定）", example = "缺少必填字段: datetype")
	public String msg;
}
