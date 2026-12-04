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
 * 仅 OpenAPI 文档；隐私指引查询 data.owner_setting（微信 getprivacysetting 响应对象透传；仓库仅处理后列固定键，其余键微信定义原样返回）。
 * store_expire_timestamp：微信秒级时间戳 >0 时转换为 yyyy-MM-dd 字符串（系统时区；Number→longValue、Boolean true→1、字符串→前导数字解析）；≤0/无法解析 → 原值透传。
 */
@Schema(name = "WechatWxaPrivacyGetOwnerSetting")
public class WechatWxaPrivacyGetOwnerSettingDoc {

	@Schema(description = "存储期限：微信秒级时间戳>0 → yyyy-MM-dd（系统时区）；否则原值透传（WxaGetPrivacySettingService.postProcessOwnerSettingStoreExpire）", example = "2026-12-31")
	public Object store_expire_timestamp;
}
