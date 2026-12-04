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
 * 仅 OpenAPI 文档；删除菜单 data（恒 1 键 status，**三态**）：true 成功；false 微信 create 失败；[] Redis 写失败。
 */
@Schema(name = "WechatMenuRemoveData")
public class WechatMenuRemoveDataDoc {

	@Schema(description = "结果三态：true 成功 / false 微信推送失败 / [] Redis 写失败", example = "true")
	public Object status;
}
