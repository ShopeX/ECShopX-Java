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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；小程序 URL Link 请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：query/form 同名键覆盖 body**；只取 path/query/env_version 三键。
 *
 * <p>**三键均必填（缺失即嵌入 422）**：path 空白 → 「小程序页面路径必填」；
 * query 为 null/空串/空 Map/空集合/空数组 → 「进入小程序时的query必填」；
 * env_version 缺失/空白/非 release|trial|develop → 「请填写正确的小程序版本」。
 *
 * <p>**query 实际发给微信的取值**：Map → 按键排序后 URL 编码；集合/数组 → 按下标 0..n 作键；
 * **字符串/数字/布尔虽通过校验但发给微信的 query 为空串**。
 */
@Schema(
		name = "WechatFrontWxaUrlLinkBody",
		description = "小程序 URL Link 请求体（path/query/env_version；query/form 覆盖 body）")
public class WechatFrontWxaUrlLinkBodyDoc {

	@Schema(
			description = "小程序页面路径（**必填**；trim 后空白 → 嵌入 422「小程序页面路径必填」）",
			example = "pages/item/espier-detail")
	public Object path;

	@Schema(
			description = "进入小程序的 query（**必填**；对象按键排序编码、数组按下标编码；"
					+ "**字符串/数字/布尔通过校验但实际发空 query**；空值 → 嵌入 422）",
			example = "{\"id\":\"3001\"}")
	public Object query;

	@Schema(
			description = "小程序版本（**必填**；只接受 release/trial/develop，否则嵌入 422「请填写正确的小程序版本」）",
			example = "release",
			allowableValues = {"release", "trial", "develop"})
	public Object env_version;
}
