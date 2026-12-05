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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经纬度逆解析成功信封（标准 ApiResult）。**data 三态**：高德 {address,address_component} / 腾讯 result 整段对象（**键由腾讯 API 决定**：location/address_component/formatted_addresses/reference 等，动态透传不枚举）/ 非数字、配置无效、第三方异常 → []（**全部异常被 service catch 归空数组**）。
 */
@Schema(name = "DistributionAreaByJwdSuccessEnvelope")
public class DistributionAreaByJwdSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "高德 2 键对象 / 腾讯 result 动态对象 / []", oneOf = {DistributionAreaByJwdAmapDataDoc.class, java.util.Map.class, java.util.List.class})
	public Object data;
}
