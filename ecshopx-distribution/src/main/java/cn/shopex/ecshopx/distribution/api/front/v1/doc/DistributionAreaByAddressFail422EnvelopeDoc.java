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
 * 仅 OpenAPI 文档；地图配置失败（**真实 HTTP 422 标准 ApiResult**，ResourceException → 类级 resource=PLAIN）。文案：地图配置无效，无法完成地理编码（多语言；无 amap/tencent 配置或 type 无效）。
 */
@Schema(name = "DistributionAreaByAddressFail422Envelope")
public class DistributionAreaByAddressFail422EnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "错误文案（多语言）", example = "地图配置无效，无法完成地理编码")
	public String msg;
}
