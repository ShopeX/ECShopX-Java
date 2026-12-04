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
 * 仅 OpenAPI 文档；尝试发布成功 data（恒 1 键 message，三种固定文案）。
 * 微信 getlatestauditstatus：status=1 → 「小程序审核失败，请查看失败原因」（weapp audit_status=2 行回写 1+reason）；status=2 → 「小程序正在审核」；
 * 其他 → 调 release（errcode 0/85052 均成功）→ 「小程序发布成功」（weapp audit_status=2 → 0+release_status=1+release_ver；=0 → release_status=1+release_ver；其他/无行不写）。
 */
@Schema(name = "WechatWxaTryReleaseData")
public class WechatWxaTryReleaseDataDoc {

	@Schema(description = "结果文案：小程序审核失败，请查看失败原因 / 小程序正在审核 / 小程序发布成功", example = "小程序发布成功")
	public String message;
}
