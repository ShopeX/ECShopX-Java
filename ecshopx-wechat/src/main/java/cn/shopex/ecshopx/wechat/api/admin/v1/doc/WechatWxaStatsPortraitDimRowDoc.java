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
 * 仅 OpenAPI 文档；用户画像维度行（微信原行键透传，须含 value 键才保留）。
 * 处理：value 宽松数字化（无法解析 → 0）；value=0 的行剔除；按 value 降序。
 * devices 维度额外：name=未知 的行移到末尾；行数 >9 → 保留前 9 + 追加 {name:其他,value:其余行 value 之和}。
 */
@Schema(name = "WechatWxaStatsPortraitDimRow")
public class WechatWxaStatsPortraitDimRowDoc {

	@Schema(description = "维度取值名（微信透传；devices 的 未知 移末尾、超 9 行聚合为 其他）", example = "男")
	public Object name;

	@Schema(description = "维度计数（微信透传；0 值行剔除；降序排列）", example = "35")
	public Object value;
}
