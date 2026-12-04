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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户画像请求体（@FlexibleBody(required=false) Map；query 归并后 **body.putAll 全键覆盖（含 null）**）。
 * wxaAppId：falsy → 422「wxappid 必填」；无本公司绑定校验；token 400001 重映射嵌入 500。
 * queryType：**String.valueOf 后 trim**（非字符串也字符串化），空白 → yesterday；须 yesterday/weekly/monthly 否则 422「时间间隔不符合要求！」。
 * 窗口（系统时区，昨日起算）：yesterday=昨日；weekly=昨日-6..昨日；monthly=昨日-29..昨日。
 */
@Schema(name = "WechatWxaStatsPortraitBody")
public class WechatWxaStatsPortraitBodyDoc {

	@Schema(description = "小程序 appid（业务必填；falsy → 422「wxappid 必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "统计窗口（yesterday/weekly/monthly；空白 → yesterday；其他 → 422）", example = "yesterday")
	public String queryType;
}
