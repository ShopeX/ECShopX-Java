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


package cn.shopex.ecshopx.thirdparty.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；第三方地图配置行（toColumnMap 恒 8 键；type/app_key/app_secret null→空串；is_default 输出 0/1 整数）。
 */
@Schema(name = "ThirdPartyMapSettingRow")
public class ThirdPartyMapSettingRowDoc {

	@Schema(description = "配置ID", example = "9")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "第三方类型（amap 高德 / tencent 腾讯；null→空串）", example = "amap")
	public String type;

	@Schema(description = "第三方控制台 key（null→空串）", example = "amap-demo-key")
	public String app_key;

	@Schema(description = "第三方控制台秘钥（null→空串）", example = "amap-demo-secret")
	public String app_secret;

	@Schema(description = "是否默认（0/1 整数；null/false → 0）", example = "1")
	public Integer is_default;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764892800")
	public Integer updated;
}
