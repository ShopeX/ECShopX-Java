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
 * 仅 OpenAPI 文档；某天概况趋势请求体（@FlexibleBody(required=false) Map；query 归并后 **body.putAll 全键覆盖（含 null）**）。
 * wxaAppId：falsy（null/false/0/空串/字符串0/空集合）→ 422「wxappid 必填」。
 * date：falsy → 昨日 yyyyMMdd（系统时区）；数字须整数（小数 → 422「date 须为 yyyyMMdd 整数日期」）；须 \d{8}（否则 422「date 须为 8 位 yyyyMMdd」）且真实日历日（否则 422「date 非法或不存在该日历日」）。
 */
@Schema(name = "WechatWxaStatsSummaryByDateBody")
public class WechatWxaStatsSummaryByDateBodyDoc {

	@Schema(description = "小程序 appid（业务必填；falsy → 422「wxappid 必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "统计日 yyyyMMdd（缺省昨日；整数或 8 位数字串；须真实日历日）", example = "20261203")
	public Object date;
}
