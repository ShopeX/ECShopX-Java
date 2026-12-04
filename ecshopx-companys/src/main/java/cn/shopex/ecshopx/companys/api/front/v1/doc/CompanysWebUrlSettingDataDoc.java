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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；外部链接配置 data（写侧固定 4 键 mycoach/aftersales/classhour/arranged，值可 null；存储对象全量透传）。
 * **登录 mobile 非空 → arranged/classhour/mycoach 三键字符串值追加 &userData={URLEncode(Base64(mobile))}**（null 值 → 仅 suffix；aftersales 不追加）。
 */
@Schema(name = "CompanysWebUrlSettingData")
public class CompanysWebUrlSettingDataDoc {

	@Schema(description = "我的教练链接（登录时追加 userData）", nullable = true)
	public Object mycoach;

	@Schema(description = "售后链接（**不追加 userData**）", nullable = true)
	public Object aftersales;

	@Schema(description = "课时链接（登录时追加）", nullable = true)
	public Object classhour;

	@Schema(description = "约课链接（登录时追加）", nullable = true)
	public Object arranged;
}
