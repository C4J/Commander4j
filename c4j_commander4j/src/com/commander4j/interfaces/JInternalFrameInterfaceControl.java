package com.commander4j.interfaces;

/**
 * @author David Garratt
 *
 * Project Name : Commander4j
 *
 * Filename     : JInternalFrameInterfaceControl.java
 *
 * Package Name : com.commander4j.interfaces
 *
 * License      : GNU General Public License
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * http://www.commander4j.com/website/license.html.
 *
 */

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.ExecutionException;

import javax.swing.DefaultListModel;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

import org.apache.logging.log4j.Logger;

import com.commander4j.db.JDBLanguage;
import com.commander4j.gui.JButton4j;
import com.commander4j.gui.JDesktopPane4j;
import com.commander4j.gui.JList4j;
import com.commander4j.gui.JScrollPane4j;
import com.commander4j.gui.JToggleButton4j;
import com.commander4j.sys.Common;
import com.commander4j.thread.InterfaceThread;
import com.commander4j.util.JUtility;

public class JInternalFrameInterfaceControl extends javax.swing.JInternalFrame
{

	private JList4j<String> Status;

	private static final long serialVersionUID = 1;
	private JDesktopPane4j jDesktopPane1;
	private JButton4j jButtonCancel;

	final JToggleButton4j startToggleButton = new JToggleButton4j(Common.icon_ok_16x16);
	private boolean threadsRunning = false;
	private boolean transitioning = false;
	private DefaultListModel<String> model = new DefaultListModel<String>();
	private JDBLanguage lang = new JDBLanguage(Common.selectedHostID, Common.sessionID);
	private final Logger logger = org.apache.logging.log4j.LogManager.getLogger(JInternalFrameInterfaceControl.class);
	InterfaceThread interfaceThread;

	public JInternalFrameInterfaceControl()
	{
		super();

		// Closing is routed through closeRequested() : the frame must stay open
		// if the user answers No, and while running threads are being stopped
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addInternalFrameListener(new InternalFrameAdapter()
		{
			public void internalFrameClosing(final InternalFrameEvent e)
			{
				closeRequested();
			}
		});
		initGUI();
		interfaceThread = new InterfaceThread(Common.selectedHostID, Common.sessionID);
	}

	private void closeRequested()
	{
		if (transitioning)
		{
			JUtility.errorBeep();
			return;
		}

		int question = JOptionPane.showConfirmDialog(Common.mainForm, "Close Interface ?", "Confirm", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);
		if (question == 0)
		{
			if (threadsRunning)
			{
				changeThreadState(false, true);
			}
			else
			{
				dispose();
			}
		}
	}

	private void updateStatusLog(String text)
	{
		String time = JUtility.now();

		int pos = Status.getModel().getSize();
		model.add(pos, time + " " + text);
		Status.setSelectedIndex(pos);
		Status.ensureIndexIsVisible(pos);
	}

	private void setTransitioning(boolean state)
	{
		transitioning = state;
		startToggleButton.setEnabled(state == false);
		jButtonCancel.setEnabled(state == false);
	}

	// The toggle follows what actually happened, not what was clicked
	private void syncStartButton()
	{
		startToggleButton.setSelected(threadsRunning);
		if (threadsRunning)
		{
			startToggleButton.setText(lang.get("btn_Interface_Stop"));
		}
		else
		{
			startToggleButton.setText(lang.get("btn_Interface_Start"));
		}
	}

	// InterfaceThread.startupThreads() / shutdownThreads() sleep and wait for
	// threads to end (stopping takes over 6 seconds), so they run on a
	// SwingWorker with both buttons disabled until the change has completed
	private void changeThreadState(final boolean start, final boolean closeWhenDone)
	{
		setTransitioning(true);

		if (start)
		{
			updateStatusLog("Starting threads.");
		}
		else
		{
			updateStatusLog("Stopping threads.");
		}

		new SwingWorker<Void, Void>()
		{
			@Override
			protected Void doInBackground()
			{
				if (start)
				{
					interfaceThread.startupThreads();
				}
				else
				{
					interfaceThread.shutdownThreads();
				}
				return null;
			}

			@Override
			protected void done()
			{
				try
				{
					get();
					threadsRunning = start;
					if (start)
					{
						updateStatusLog("Threads started.");
					}
					else
					{
						updateStatusLog("Threads stopped.");
					}
				}
				catch (InterruptedException ex)
				{
					Thread.currentThread().interrupt();
				}
				catch (ExecutionException ex)
				{
					logger.error("Interface thread state change failed", ex.getCause());
					if (start)
					{
						updateStatusLog("Start failed : " + ex.getCause());
					}
					else
					{
						updateStatusLog("Stop failed : " + ex.getCause());
					}
				}

				syncStartButton();
				setTransitioning(false);

				if (closeWhenDone && threadsRunning == false)
				{
					dispose();
				}
			}
		}.execute();
	}

	private void initGUI()
	{
		try
		{
			this.setPreferredSize(new java.awt.Dimension(637, 311));
			this.setBounds(25, 25, 592, 285);
			setVisible(true);
			this.setTitle("Message Processing");
			this.setClosable(true);
			this.setIconifiable(true);

			jDesktopPane1 = new JDesktopPane4j();

			this.getContentPane().add(jDesktopPane1, BorderLayout.CENTER);
			jDesktopPane1.setLayout(null);

			jButtonCancel = new JButton4j(Common.icon_close_16x16);
			jDesktopPane1.add(jButtonCancel);
			jButtonCancel.setText(lang.get("btn_Close"));
			jButtonCancel.setBounds(279, 218, 162, 32);
			jButtonCancel.setMnemonic(java.awt.event.KeyEvent.VK_C);
			jButtonCancel.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					closeRequested();
				}
			});

			startToggleButton.setSelectedIcon(Common.icon_cancel_16x16);
			startToggleButton.addActionListener(new ActionListener()
			{
				public void actionPerformed(final ActionEvent e)
				{
					changeThreadState(startToggleButton.isSelected(), false);
				}
			});
			startToggleButton.setText(lang.get("btn_Interface_Start"));
			startToggleButton.setBounds(115, 218, 162, 32);
			jDesktopPane1.add(startToggleButton);

			JScrollPane4j scrollPane = new JScrollPane4j(JScrollPane4j.List);
			scrollPane.setBounds(20, 12, 543, 198);
			jDesktopPane1.add(scrollPane);

			{
				Status = new JList4j<String>(model);
				scrollPane.setViewportView(Status);
				Status.setFocusable(false);
			}

		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

}
