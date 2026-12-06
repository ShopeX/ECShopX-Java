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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 解密手机成功信封（标准 ApiResult，front MembersController.getNoAuthDecryptPhoneNumber）。
 * 证据：{@code MemberNoAuthDecryptPhoneService}——code2Session（第三方微信）→ AES/CBC 解密 encryptedData →
 * **微信手机号 payload JSON 原样透传**（Map 反序列化，键集=微信 getPhoneNumber 加密数据协议：
 * phoneNumber/purePhoneNumber/countryCode/watermark{timestamp,appid}；依赖证据 WxJava
 * {@code WxMaPhoneNumberInfo}/{@code Watermark} bean 字段；本仓消费方读取 purePhoneNumber，
 * H5WxappPreLoginService:98）。键值由微信运行时决定，未做裁剪或改写。
 * 副作用：第三方微信 code2Session 调用；无写库。
 */
@Schema(name = "MembersFrontDecryptPhoneSuccessEnvelope")
public class MembersFrontDecryptPhoneSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "微信手机号 payload（原样透传）")
	public MembersFrontDecryptPhoneDataDoc data;

	@Schema(name = "MembersFrontDecryptPhoneData",
			description = "微信 getPhoneNumber 解密 payload（键集见 WxMaPhoneNumberInfo；值由微信决定）")
	public static class MembersFrontDecryptPhoneDataDoc {

		@Schema(description = "带区号手机号（微信返回）", example = "13800138000")
		public String phoneNumber;

		@Schema(description = "不带区号手机号（本仓登录链消费键）", example = "13800138000")
		public String purePhoneNumber;

		@Schema(description = "区号（微信返回，如 86）", example = "86")
		public String countryCode;

		@Schema(description = "水印（微信返回：timestamp/appid）")
		public MembersFrontDecryptPhoneWatermarkDoc watermark;
	}

	@Schema(name = "MembersFrontDecryptPhoneWatermark")
	public static class MembersFrontDecryptPhoneWatermarkDoc {

		@Schema(description = "水印时间戳（微信返回，字符串）", example = "1700000000")
		public String timestamp;

		@Schema(description = "小程序 appid（微信返回）", example = "wx1234567890abcdef")
		public String appid;
	}
}
