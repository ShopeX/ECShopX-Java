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
 * 仅 OpenAPI 文档；更新第三方地图配置请求体（@FlexibleBody(required=false) Map + mergeInputLikeFlexibleResolver）。
 * jsonLike → query/表单参数与 body 合并（body 覆盖）；否则 body 优先，body null 用参数表。4 键，未知键忽略。
 * map_type：toString trim 必填（空白 → 422「地图配置类型必填！」；**无枚举校验**，惯例 amap/tencent）。app_key：trim 必填（「key必填！」）。
 * is_default：必填且仅 Boolean / 整数 0/1（含 0.0/1.0）/ 字符串「0」「1」（null/其他 → 422「参数有误」）。
 * app_secret：可选（toString 原样不 trim，null → 空串）。
 * 副作用（事务）：is_default=1 → 本公司全部行置非默认；=0 → 对侧类型行置默认（tencent↔amap）；同 type UPSERT。
 */
@Schema(name = "ThirdPartyMapSettingSetBody")
public class ThirdPartyMapSettingSetBodyDoc {

	@Schema(description = "地图类型（trim 必填；无枚举校验，惯例 amap/tencent；空白 → 422「地图配置类型必填！」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "amap")
	public String map_type;

	@Schema(description = "第三方控制台 key（trim 必填；空白 → 422「key必填！」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "amap-demo-key")
	public String app_key;

	@Schema(description = "是否默认（必填；仅 Boolean/整数0/1/字符串「0」「1」；其他 → 422「参数有误」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object is_default;

	@Schema(description = "第三方控制台秘钥（可选；toString 原样不 trim，null → 空串）", example = "amap-demo-secret")
	public String app_secret;
}
