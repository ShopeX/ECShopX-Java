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
 * 仅 OpenAPI 文档；is_valid 业务失败 data（HTTP 200 嵌入 422，ResourceException → 方法级 resource=DINGO，无 code 键；**fieldErrors 不被展开**）。文案：店铺查询错误.（指定 id 查询空）/ 经纬度范围错误.（lng∉±180/lat∉±90）/ 地图服务未配置 / 地址识别失败（MapGeocodeClient）。
 */
@Schema(name = "DistributionIsValidBizFailData")
public class DistributionIsValidBizFailDataDoc {

	@Schema(description = "错误文案（四种）", example = "店铺查询错误.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
