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
 * 仅 OpenAPI 文档；回退版本 data.message 非 null 形态（微信 REVERT_CODE_RELEASE 响应 JSON 整体透传，errcode=0 时才非 null）。
 * 键由微信定义；固定可证键 errcode（service 读取判 0/87011/87012/-1）、errmsg（微信接口族信封键）。其余键原样透传。
 */
@Schema(name = "WechatWxaRevertMessage")
public class WechatWxaRevertMessageDoc {

	@Schema(description = "微信业务码（此对象出现时恒 0；87011/87012/-1 走失败，其他非 0 → message=null）", example = "0")
	public Integer errcode;

	@Schema(description = "微信提示文案（透传）", example = "ok")
	public String errmsg;
}
