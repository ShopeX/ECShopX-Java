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
 * 仅 OpenAPI 文档；第三方地图配置查询 data（恒 2 键）。
 * 有行：total_count=行数，list=全部行（ORDER BY id DESC）。无行：total_count 恒 1，list=[默认配置行 或 []]——
 * 默认行取 is_default=true LIMIT 1；无默认且平台 amap key/secret 均非空 → **INSERT amap 默认行（GET 写副作用）**；否则元素为 []。
 * 无行分支经防击穿缓存 prevention:map_default_info:{sha1(companyId)}（TTL 60s）。
 */
@Schema(name = "ThirdPartyMapSettingGetData")
public class ThirdPartyMapSettingGetDataDoc {

	@Schema(description = "总数（有行=行数；无行恒 1）", example = "1")
	public Long total_count;

	@Schema(description = "行数组（有行=全部配置行；无行=单元素 [默认行对象 或 []]）")
	public java.util.List<Object> list;
}
