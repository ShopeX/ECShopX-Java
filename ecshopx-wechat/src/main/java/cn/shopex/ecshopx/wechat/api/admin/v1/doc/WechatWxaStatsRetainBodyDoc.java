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
 * 仅 OpenAPI 文档；访问留存请求体（@FlexibleBody(required=false) Map；query 参数经 FlexibleHttpServletParameterMap 归并（trim/[] 后缀/嵌套括号折叠）后 **body.putAll 全键覆盖（含 null）**）。
 * wxaAppId：falsy（null/false/0/空串/字符串0/空集合）→ 422「wxappid 必填」；trim 后走 token 服务（**无本公司绑定校验**）。
 * queryType：空白 → yesterday；枚举 yesterday/weekly/monthly，其他 → 422「时间间隔不符合要求！」。
 * 日期窗（系统时区）：yesterday=昨日单天；weekly=昨日往前 6 天共 7 天；monthly=昨日往前 29 天共 30 天。
 */
@Schema(name = "WechatWxaStatsRetainBody")
public class WechatWxaStatsRetainBodyDoc {

	@Schema(description = "小程序 appid（业务必填；falsy → 422「wxappid 必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "统计窗口（yesterday/weekly/monthly；空白 → yesterday；其他 → 422）", example = "yesterday")
	public String queryType;
}
