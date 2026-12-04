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
 * 仅 OpenAPI 文档；多客服回复查询 data（恒 1 键 isOpenKfReply:Boolean，**键名驼峰**）。
 * 判定：Redis transfer:{sha1(appid+set_open_kf_reply)} 值严格等于字符串「true」→ true，其余（含缺失）→ false。
 * appid=JWT authorizer_appid String.valueOf（**本端点不 trim**，代码原样）。
 */
@Schema(name = "WechatOpenKfReplyGetData")
public class WechatOpenKfReplyGetDataDoc {

	@Schema(description = "是否开启多客服回复（Redis 值=「true」才 true）", example = "true")
	public Boolean isOpenKfReply;
}
