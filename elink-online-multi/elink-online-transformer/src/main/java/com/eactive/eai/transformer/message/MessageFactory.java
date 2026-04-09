package com.eactive.eai.transformer.message;

import com.eactive.eai.transformer.SystemKeys;
import com.eactive.eai.transformer.layout.Layout;
import com.eactive.eai.transformer.layout.LayoutManager;
import com.eactive.eai.transformer.layout.LayoutNotFoundException;
import com.eactive.eai.transformer.util.Logger;

import java.time.Duration;

import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;

public class MessageFactory {
	private static Logger logger = Logger.getLogger("transformer");

	private static final CacheManager CACHE_MANAGER = CacheManagerBuilder.newCacheManagerBuilder().build(true);

	static Cache<String, Message> cache = null;
	static Cache<String, Message> cachePermenent = null;

	private int cacheSize = 0;
	private int cacheIdle = 0;
	private int permCacheSize = 0;
	private boolean cacheOnStartup = false;

	public void initCache() {
		try {
			cacheSize = Integer.parseInt(System.getProperty(SystemKeys.TRANSFROMER_LAYOUT_CACHE_SIZE, SystemKeys.LAYOUT_CACHE_SIZE_DEFAULT));
			cacheIdle = Integer.parseInt(System.getProperty(SystemKeys.TRANSFROMER_LAYOUT_CACHE_IDLE_SEC, SystemKeys.LAYOUT_CACHE_IDLE_DEFAULT));
			permCacheSize = Integer.parseInt(System.getProperty(SystemKeys.TRANSFROMER_LAYOUT_PERMCACHE_SIZE, SystemKeys.LAYOUT_PERMCACHE_SIZE_DEFAULT));

			cacheOnStartup = SystemKeys.isLayoutCacheOnStartup();

			int layoutSize = LayoutManager.getManager().getLayouts().size();
			if (cacheOnStartup) {
				cacheSize = layoutSize + 100;
				logger.warn("MessageFactory layoutSize -> cacheSize : " + layoutSize);
			}
			logger.warn(">> MessageFactory initCache");
			logger.warn(String.format("%s = %s", SystemKeys.TRANSFROMER_LAYOUT_CACHE_SIZE, cacheSize));
			logger.warn(String.format("%s = %s", SystemKeys.TRANSFROMER_LAYOUT_CACHE_IDLE_SEC, cacheIdle));
			logger.warn(String.format("%s = %s", SystemKeys.TRANSFROMER_LAYOUT_PERMCACHE_SIZE, permCacheSize));

			Cache<String, Message> oldLayoutCache = CACHE_MANAGER.getCache("layout", String.class, Message.class);
			if (oldLayoutCache != null) {
				CACHE_MANAGER.removeCache("layout");
			}
			Cache<String, Message> oldPermanentCache = CACHE_MANAGER.getCache("permanentlayout", String.class, Message.class);
			if (oldPermanentCache != null) {
				CACHE_MANAGER.removeCache("permanentlayout");
			}

			CacheConfigurationBuilder<String, Message> layoutConfig = CacheConfigurationBuilder
					.newCacheConfigurationBuilder(String.class, Message.class, ResourcePoolsBuilder.heap(cacheSize));

			if (cacheIdle > 0) {
				layoutConfig = layoutConfig
						.withExpiry(ExpiryPolicyBuilder.timeToIdleExpiration(Duration.ofSeconds(cacheIdle)));
			} else {
				layoutConfig = layoutConfig.withExpiry(ExpiryPolicyBuilder.noExpiration());
			}

			cache = CACHE_MANAGER.createCache("layout", layoutConfig);

			cachePermenent = CACHE_MANAGER.createCache("permanentlayout",
					CacheConfigurationBuilder
							.newCacheConfigurationBuilder(String.class, Message.class, ResourcePoolsBuilder.heap(permCacheSize))
							.withExpiry(ExpiryPolicyBuilder.noExpiration()));

			if (cacheOnStartup) {
				long ms = System.currentTimeMillis();
				String[] layoutNames = LayoutManager.getManager().getAllLayoutName();
				for (int p = 0; p < layoutNames.length; p++) {
					instance.getMessage(layoutNames[p]);
				}
				logger.warn(String.format("MessageFactory load to cache layouts : %,d, elapse ms : %,d",
						layoutNames.length, (System.currentTimeMillis() - ms)));
			}
		} catch (Exception e) {
			logger.error("MessageFactory cache create error", e);
		}
	}

	public static Cache<String, Message> getCachePermenent() {
		return cachePermenent;
	}

	public static void setCachePermenent(Cache<String, Message> cachePermenent) {
		MessageFactory.cachePermenent = cachePermenent;
	}

	public int getCacheSize() {
		return cacheSize;
	}

	public void setCacheSize(int cacheSize) {
		this.cacheSize = cacheSize;
	}

	public int getCacheIdle() {
		return cacheIdle;
	}

	public void setCacheIdle(int cacheIdle) {
		this.cacheIdle = cacheIdle;
	}

	public int getPermCacheSize() {
		return permCacheSize;
	}

	public void setPermCacheSize(int permCacheSize) {
		this.permCacheSize = permCacheSize;
	}

	private static MessageFactory instance = new MessageFactory();

	public static MessageFactory getFactory() {
		return instance;
	}

	// ----------------------------------------------------
	// Cache 작업 : 2009.11.18
	// 메모리 동기화시에 수행해야 함
	public boolean removeCache(String layoutName) {
		boolean permanet = false;
		boolean temp = false;
		if (cachePermenent != null && cachePermenent.containsKey(layoutName)) {
			cachePermenent.remove(layoutName);
			permanet = true;
		}

		if (cache != null && cache.containsKey(layoutName)) {
			cache.remove(layoutName);
			temp = true;
		}
		return (permanet || temp);
	}

	public boolean removeCache() {
		try {
			cachePermenent.clear();
		} catch (Exception e) {
			return false;
		}
		try {
			cache.clear();
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	public boolean checkPerment(String layoutName) {
		return cachePermenent != null && cachePermenent.containsKey(layoutName);
	}

	// ----------------------------------------------------
	public void init(String layoutName) {
		try {
			Layout layout = LayoutManager.getManager().getLayoutByName(layoutName);

			if (layout == null) {
				throw new LayoutNotFoundException("해당 레이아웃을 찾지 못했습니다. - '" + layoutName + "'", layoutName);
			}

			Message message = null;
			message = (Message) layout.getRootItem();
			message = (Message) message.clone();
			message.createObject();
			message.initOccMin();
			cachePermenent.put(layoutName, message);
			logger.info("permanent cache load success : " + layoutName);
		} catch (Exception e) {
			logger.error("permanent cache load fail : " + layoutName);
		}
	}

	/**
	 * 모니터링 화면에서만 사용하기 위해서
	 * 
	 * @param layoutName
	 * @return
	 */
	public Message getMessageForMonitoring(String layoutName) {
		String layoutTypeName = "";
		try {
			Layout layout = LayoutManager.getManager().getLayoutByName(layoutName);

			if (layout == null) {
				throw new LayoutNotFoundException("해당 레이아웃을 찾지 못했습니다. - '" + layoutName + "'", layoutName);
			}
			layoutTypeName = layout.getLayoutType().getName();

			Message message = null;
			message = (Message) layout.getRootItem();
			message = (Message) message.clone();
			message.createObject();
			message.initOccMin();
			// ------------------------------------------------------
			return (Message) message.clone();

		} catch (Exception e) {
			throw new MessageException("cannot create message - (" + layoutTypeName + ", '" + layoutName + "')", e);
		}
	}

	public Message getMessage(String layoutName) {

		String layoutTypeName = "";
		try {
			Message element = cache.get(layoutName);
			if (element == null) {
				element = cachePermenent.get(layoutName);
			}
			if (element != null) {
				return (Message) element.clone();
			} else {
				Layout layout = LayoutManager.getManager().getLayoutByName(layoutName);
//				long c = System.currentTimeMillis();
				if (layout == null) {
					throw new LayoutNotFoundException("해당 레이아웃을 찾지 못했습니다. - '" + layoutName + "'", layoutName);
				}
				layoutTypeName = layout.getLayoutType().getName();

				Message message = null;
				message = (Message) layout.getRootItem();
				// ------------------------------------------------------
				// TEST 메모리 문제로 임시로 처리하도록함
				// Layout.init() 에서 주석처리함
				// 2009.07.06
				// Message Clone & createObject : 2009.11.17
				message = (Message) message.clone();
				message.createObject();
				message.initOccMin();
				cache.put(layoutName, message);
				// ------------------------------------------------------
				return (Message) message.clone();
			}

		} catch (Exception e) {
			throw new MessageException("cannot create message - (" + layoutTypeName + ", '" + layoutName + "')", e);
		}
	}

	public Message createMessage(String layoutTypeName) {
		if ("ASCII".equals(layoutTypeName) || "BYTES".equals(layoutTypeName)) {
			return new BytesMessage();
//		} else if ("FML".equals(layoutTypeName) || "FML32".equals(layoutTypeName)) {
//			return new FMLMessage();
		} else if ("OBJECT".equals(layoutTypeName)) {
			return new ObjectMessage();
		} else if ("XML".equals(layoutTypeName)) {
			return new XMLMessage();
//		} else if ("UXML".equals(layoutTypeName)) {
//			return new UXMLMessage();
		} else if ("JSON".equals(layoutTypeName)) {
			return new JSONMessage();
//		} else if ("UJSON".equals(layoutTypeName)) {
//			return new UJSONMessage();
//		} else if ("HJSON".equals(layoutTypeName)) {
//			return new HJSONMessage();
		} else if ("EBCDIC".equals(layoutTypeName)) {
			return new EbcdicMessage();
		} else if ("CARD".equals(layoutTypeName)) {
			return new CardMessage();
		} else if ("COMBYTES".equals(layoutTypeName)) {
			return new CommonBytesMessage();
		} else if ("COMEBCDIC".equals(layoutTypeName)) {
			return new CommonEbcdicMessage();
		} else if ("VASCII".equals(layoutTypeName) || "VBYTES".equals(layoutTypeName)) {
			return new VariableBytesMessage();
		} else if ("VFIELD".equals(layoutTypeName)) {
			return new VariableFieldMessage();
		} else if ("VEBCDIC".equals(layoutTypeName)) {
			return new VariableEbcdicMessage();
		} else if ("FULLBYTES".equals(layoutTypeName)) {// 바이패스 위해서
			return new FullBytesMessage();
		} else if ("MVBYTES".equals(layoutTypeName)) {// 오류 파싱을 위해서
			return new MonitoringVBytesMessage();
		} else if ("MVEBCDIC".equals(layoutTypeName)) {// 오류 파싱을 위해서
			return new MonitoringVEbcdicMessage();
		} else if ("ODDBYTES".equals(layoutTypeName)) {// 인뱅 금결원 응답전문
			return new OddBytesMessage();
		} else if ("DELIMITER".equals(layoutTypeName)) {
			return new DelimiterMessage();
		} else {
			throw new MessageException("cannot create message. unsupported layout type - " + layoutTypeName);
		}

	}
}
