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
 * 仅 OpenAPI 文档；多客服回复设置请求体（@FlexibleBody(required=false) Map；body 键 isOpenKfReply 优先（含 null），否则 query/表单参数 trim）。
 * isOpenKfReply：Boolean 或字符串「true」→ 开启（**其余值原样 String.valueOf 存 Redis**，查询侧仅「true」算开启）；null/缺省 → 回显与存储均「false」。
 * 开启且本公司客服列表为空 → 422「不存在客服人员，请先添加客服后再开启」。appid 空白 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。
 * 副作用：微信 getkflist（+在线列表）只读校验 + Redis SET transfer:{sha1(appid+set_open_kf_reply)}。
 */
@Schema(name = "WechatOpenKfReplySetBody")
public class WechatOpenKfReplySetBodyDoc {

	@Schema(description = "是否开启多客服回复（Boolean/「true」开启；其余原样存；null → false）", example = "true")
	public Object isOpenKfReply;
}
