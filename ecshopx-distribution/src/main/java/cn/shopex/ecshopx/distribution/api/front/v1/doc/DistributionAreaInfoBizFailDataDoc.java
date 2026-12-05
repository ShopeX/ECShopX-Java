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
 * 仅 OpenAPI 文档；逆地址解析业务失败 data（HTTP 200 嵌入 422，ResourceException → 方法级 DINGO，无 code 键）。文案：地图配置无效，无法完成地理编码（无默认地图配置，**MessageSource 多语言**）/ 参数有误（type 非 amap/tencent）/ 地理位置信息获取失败（解析结果空）。
 */
@Schema(name = "DistributionAreaInfoBizFailData")
public class DistributionAreaInfoBizFailDataDoc {

	@Schema(description = "错误文案（三种，多语言）", example = "地图配置无效，无法完成地理编码")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
